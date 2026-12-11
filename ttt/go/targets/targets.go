// Package targets exists only to pin the libraries under analysis as module
// requirements, so go-ttt can load them with `-dir targets`. It is never built into
// the analyser itself, which stays dependency-free.
//
// Add a target by adding a blank import here and running `go mod tidy`.
package targets

import (
	_ "golang.org/x/image/font/sfnt"

	_ "github.com/goccy/go-json"
	_ "github.com/piprate/json-gold/ld"
	_ "gopkg.in/yaml.v3"

	_ "github.com/ledongthuc/pdf"
)
