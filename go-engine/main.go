package main

import (
	"encoding/json"
	"log"
	"net"
	"net/http"
	"strings"
)

type Result struct {
	Target string   `json:"target"`
	IPs    []string `json:"ips,omitempty"`
	Names  []string `json:"names,omitempty"`
	Error  string   `json:"error,omitempty"`
}

func health(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(map[string]string{
		"service": "OSINT Go Network Engine",
		"status":  "online",
	})
}

func dnsLookup(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Content-Type", "application/json")

	target := strings.TrimSpace(r.URL.Query().Get("target"))
	if target == "" {
		http.Error(w, "target parameter required", http.StatusBadRequest)
		return
	}

	if net.ParseIP(target) != nil {
		names, err := net.LookupAddr(target)
		result := Result{Target: target, Names: names}
		if err != nil {
			result.Error = err.Error()
		}
		json.NewEncoder(w).Encode(result)
		return
	}

	ips, err := net.LookupIP(target)
	result := Result{Target: target}
	if err != nil {
		result.Error = err.Error()
	} else {
		for _, ip := range ips {
			result.IPs = append(result.IPs, ip.String())
		}
	}

	json.NewEncoder(w).Encode(result)
}

func main() {
	http.HandleFunc("/health", health)
	http.HandleFunc("/dns", dnsLookup)

	log.Println("Go engine listening on :8081")
	log.Fatal(http.ListenAndServe(":8081", nil))
}
