#!/usr/bin/env sh
# Start the local 9Router gateway (localhost only).
exec 9router --no-browser --host 127.0.0.1 --skip-update --log
