#!/bin/bash

# Clean Go mod cache, download dependencies, and run the Go app
go clean -modcache
go mod download
go run .
