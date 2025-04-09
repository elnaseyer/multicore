test:
	gcc -o preflow preflow.c -O3 -pthread 
	time sh check-solution.sh ./preflow	
	@echo PASS all tests

check:
	gcc -fsanitize=thread -o preflow preflow.c -O3 -pthread 
	./preflow < ../../data/huge/001.in

clean:
	rm -f main *.o


