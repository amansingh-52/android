#!/bin/bash
#
# Script to check if two branches are in sync
#
# Params:
# $1 - Head Branch
# $2 - Base Branch
#
# Usage:
# ./ci-cd/scripts/checkBranchSync.sh release/v1.0 master
# ./ci-cd/scripts/checkBranchSync.sh development release/v1.0

commitsAhead=$(git rev-list --count "origin/$1..origin/$2")

echo "$2 is $commitsAhead commits ahead of $1"

if [[ $commitsAhead -gt 0 ]]; then
	echo "Please sync $1 with $2"
	exit 1
else
	echo "$1 is in sync with $2"
fi
