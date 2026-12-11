module yamlv3-03-alias-bomb

go 1.26.4

require (
	github.com/ssc-fort/go-ttt v0.0.0
	gopkg.in/yaml.v3 v3.0.1
)

replace github.com/ssc-fort/go-ttt => ../../../../../../../ttt/go
