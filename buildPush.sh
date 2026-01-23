#!/bin/sh
echo "## Starting building java project"
mvn clean install
echo "## finished building java project"

# registry="192.180.3.116:5000";  # Uncomment and set the registry if needed
registry="registry.smart.co.ke:5000";
appName="test-apis";

# UP the version
majorVersionFile=major-version.txt;
minorVersionFile=minor-version.txt;

# check if files exist; if not found, create a file and set the value to 0
if [ ! -f "$majorVersionFile" ]; then
  echo "1" > "$majorVersionFile"
fi

if [ ! -f "$minorVersionFile" ]; then
  echo "-1" > "$minorVersionFile"
fi

read -p "Do you wish to Build and Push docker image with tag $dockerImage?(Yes/No)" yn;
if [ "$yn" = "Yes" ]; then
  majorVersion=$(cat "$majorVersionFile")
  minorVersion=$(cat "$minorVersionFile")

  prevImage="$registry/$appName:$majorVersion.$minorVersion";
  echo "Previous image: $prevImage";

  minorVersion=$((minorVersion + 1));
  if [ "$minorVersion" -gt 9 ]; then
    majorVersion=$((majorVersion + 1));
    minorVersion=0;
  fi

  tag="$majorVersion.$minorVersion"
  echo "New tag: $tag";

  echo "$majorVersion" > "$majorVersionFile"
  echo "$minorVersion" > "$minorVersionFile"

  dockerImage="$registry/$appName:$tag";
  echo "Docker image to build: $dockerImage";

  echo "## - finished preparing the image version"

  echo "Start building docker image"
  docker build -t "$dockerImage" .
  echo "Finished building docker image"

  echo "Start pushing docker image"
  docker login "$registry";
  docker push "$dockerImage"
  docker logout
  echo "Finished pushing docker image"

  # Ask user for commit message
  read -rp "Enter git commit message what was the change: " COMMIT_MESSAGE

  if [ -z "$COMMIT_MESSAGE" ]; then
    echo "Error: Commit message cannot be empty"
    exit 1
  fi

  git add . && git commit -m "$COMMIT_MESSAGE" && git push origin master
  echo "Removing previous image"
  docker rmi "$prevImage"
else
  echo "Docker build skipped"
fi










