main:
	gcc -o preflow preflow.c -g -O3 -pthread
	./preflow < ../../data/railwayplanning/sample/1.in

	time sh check-solution.sh ./preflow		// for all
	@echo PASS all tests

#	./preflow < ../../data/tiny/0.in		// for one
clean:
	rm -f main *.o
