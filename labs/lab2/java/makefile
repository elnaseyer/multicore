java:
	# make this complete first and when it works
	# parallelize it and modify the makefile!
	 javac sequential.java
	 time sh check-solution.sh java Preflow

test:
	javac preflowThreads.java
	time sh check-solution.sh java PreflowT
	@echo PASS all tests

check:
	javac preflowThreads.java
	java PreflowT < ../../data/huge/001.in