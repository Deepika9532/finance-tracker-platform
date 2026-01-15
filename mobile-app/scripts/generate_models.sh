#!/bin/bash

# generate_models.sh
# Script to generate code for models, services, and other boilerplate code

echo "Generating models and boilerplate code..."

# Navigate to the project root
cd "$(dirname "$0")/.." || exit

# Check if flutter command is available
if ! command -v flutter &> /dev/null; then
    echo "Flutter is not installed or not in PATH"
    exit 1
fi

echo "Running code generation..."
flutter packages pub run build_runner build --delete-conflicting-outputs

if [ $? -eq 0 ]; then
    echo "Code generation completed successfully!"
else
    echo "Code generation failed!"
    exit 1
fi

echo "Process finished at $(date)"