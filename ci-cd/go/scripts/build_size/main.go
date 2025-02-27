package main

import (
	"constants"
	"encoding/json"
	"fmt"
	"path/filepath"
	"utils"
)

var (
	GithubToken string
	Repository  string
	Track       constants.ReleaseTrack
	Operation   OperationType
	ThreadID    string
	RootDir     string
)

func main() {
	loadEnvFromGitHub()

	apkSizeVariable, err := utils.GetRepoVariable(GithubToken, Repository, constants.APK_SIZE)
	if err != nil {
		fmt.Println("Error getting APK size variable:", err)
		return
	}

	var existingSize ReleaseWrapper
	err = json.Unmarshal([]byte(apkSizeVariable.Value), &existingSize)
	if err != nil {
		fmt.Println("Error unmarshalling APK size:", err)
		return
	}

	rootDir := filepath.Join(RootDir, downloadSubPath)
	files, err := utils.ListFilesMatchingPattern(rootDir, pattern)
	if err != nil {
		fmt.Println("Error while listing files:", err)
		return
	}

	// Aggregate file information by variant.
	filesByVariant := make(map[constants.BuildVariant]utils.FileInfo)
	for _, file := range files {
		variant := determineVariant(file.Name)
		if variant != "" {
			filesByVariant[variant] = file
		}
	}

	performOperation(filesByVariant, existingSize)
}
