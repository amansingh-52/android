package main 

/*

@author: sagar-z

USAGE: go install find_dupe_res.go; find_dupe_res

PURPOSE: Finds duplicate values defined with unique keys

eg: 
<string name="tag_your_friends">Tag your friends</string>
<string name="tag_friends>"Tag your friends</string>

*/

import (
	"fmt"
	"encoding/xml"
	"io/ioutil"
	"os"
)

type Res struct {
	Strs []Str `xml:"string"`
}

type Str struct {
	Value string `xml:",chardata"`
	Key string `xml:"name,attr"`
}

func find_dupe(elements []Str) []string {
	map_of_values := map[string]string {}
	result := []string {}

	for v := range elements {
		fmt.Println(elements[v].Value)
		_, isKeyPresent := map_of_values[elements[v].Value]
		if isKeyPresent {
			result = append(result, elements[v].Key)
		} else {
			map_of_values[elements[v].Value] = elements[v].Key
		}
	}
	return result
}

func run(fileName string) {

	// open + read file
	xmlFile, err := os.Open(fileName)
	if err != nil {
		fmt.Println("Error occurred")
		fmt.Println(err)
	}
	defer xmlFile.Close()
	byteValue, err := ioutil.ReadAll(xmlFile)

	// convert xml bytes to object
	var resources Res
	xml.Unmarshal(byteValue, &resources)

	// find dupe keys
	var dupeVars = find_dupe(resources.Strs)

	// print dupes 
	if len(dupeVars) > 0 {
		for _, element := range dupeVars {
			fmt.Printf("\n%s", element)
		}
	} else {
		fmt.Println("No dupes found!")
	}
	fmt.Printf("\n||| Found %d duplicate keys!", len(dupeVars))
	fmt.Println()
}

func main() {
	//TODO store a file type <--> path mapping
	//TODO pass file types from command line
	run("../android_gradle/AndroidCoreKit/AndroidUIKit/zdatakit/src/main/res/values/strings.xml")
}