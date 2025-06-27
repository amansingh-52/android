package utils

import (
	"bytes"
	"encoding/json"
	"fmt"
	"io"
	"log"
	"net/http"
	"os"
	"strings"
	"utils/internal/constants"
)

const (
	githubAPI     = "https://api.github.com"
	variablesPath = "%s/repos/grofers/%s/actions/variables/%s"
)

type RepoVariable struct {
	Name  string `json:"name"`
	Value string `json:"value"`
}

func GetRepoVariable(token, repo string, variableName constants.EnvironmentVariables) (*RepoVariable, error) {
	url := fmt.Sprintf(variablesPath, githubAPI, repo, string(variableName))

	resp, err := makeGitHubRequest(token, constants.GET, url, nil, http.StatusOK)
	if err != nil {
		return nil, err
	}
	defer resp.Body.Close()

	var variable RepoVariable
	if err := json.NewDecoder(resp.Body).Decode(&variable); err != nil {
		return nil, err
	}

	return &variable, nil
}

func UpdateRepoVariable(token, repo string, variableName constants.EnvironmentVariables, varValue string) error {
	url := fmt.Sprintf(variablesPath, githubAPI, repo, string(variableName))
	log.Printf("Updating variable url: %s", url)

	variable := RepoVariable{
		Name:  string(variableName),
		Value: varValue,
	}
	body, err := json.Marshal(variable)
	if err != nil {
		return err
	}

	resp, err := makeGitHubRequest(token, constants.PATCH, url, bytes.NewBuffer(body), http.StatusNoContent)
	if err != nil {
		return err
	}
	defer resp.Body.Close()

	return nil
}

func SetGitHubOutput(key, value string) error {
	githubOutput := os.Getenv("GITHUB_OUTPUT")
	if githubOutput != "" {
		file, err := os.OpenFile(githubOutput, os.O_APPEND|os.O_WRONLY, 0644)
		if err != nil {
			return fmt.Errorf("failed to open GITHUB_OUTPUT file: %w", err)
		}
		defer file.Close()

		_, err = file.WriteString(fmt.Sprintf("%s=%s\n", key, value))
		if err != nil {
			return fmt.Errorf("failed to write to GITHUB_OUTPUT file: %w", err)
		}
	}

	err := os.Setenv(fmt.Sprintf("GITHUB_OUTPUT_%s", strings.ToUpper(key)), value)
	if err != nil {
		return fmt.Errorf("failed to set environment variable: %w", err)
	}

	fmt.Printf("Set GitHub output: %s=%s\n", key, value)
	return nil
}

func setGitHubHeaders(req *http.Request, token string) {
	req.Header.Set("Authorization", "Bearer "+token)
	req.Header.Set("Accept", "application/vnd.github+json")
	if req.Method == string(constants.PATCH) || req.Method == string(constants.POST) {
		req.Header.Set("Content-Type", "application/json")
	}
}

func makeGitHubRequest(token string, method constants.RequestType, url string, body io.Reader, expectedStatus int) (*http.Response, error) {
	req, err := http.NewRequest(string(method), url, body)
	if err != nil {
		return nil, err
	}

	setGitHubHeaders(req, token)

	client := &http.Client{}
	resp, err := client.Do(req)
	if err != nil {
		return nil, err
	}

	if resp.StatusCode != expectedStatus {
		respBody, _ := io.ReadAll(resp.Body)
		defer resp.Body.Close()
		return nil, fmt.Errorf("failed request: %s - %s", resp.Status, string(respBody))
	}

	return resp, nil
}
