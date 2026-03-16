#!/bin/bash

cd "$(dirname "$0")"

echo "Creating submission archive..."
echo ""

if [ -f "Homework_3_submission.zip" ]; then
    echo "Removing old submission archive..."
    rm Homework_3_submission.zip
fi

zip -r Homework_3_submission.zip src/ test/ -x "*.DS_Store" "*/.*"

echo ""
echo "✓ Submission archive created: Homework_3_submission.zip"
echo ""
echo "Contents:"
unzip -l Homework_3_submission.zip | head -30
echo ""
echo "Ready to upload to Moodle!"

