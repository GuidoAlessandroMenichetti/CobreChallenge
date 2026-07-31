#!/bin/sh
set -e

awslocal sqs create-queue --queue-name credit_card_payment-queue
awslocal sqs create-queue --queue-name debit_card_withdrawal-queue
awslocal sqs create-queue --queue-name credit_transfer-queue
awslocal sqs create-queue --queue-name debit_automatic_payment-queue
awslocal sqs create-queue --queue-name credit_refund-queue
awslocal sqs create-queue --queue-name debit_transfer-queue
awslocal sqs create-queue --queue-name credit_deposit-queue
awslocal sqs create-queue --queue-name debit_purchase-queue
awslocal sqs create-queue --queue-name credit_cashback-queue
awslocal sqs create-queue --queue-name debit_subscription-queue
