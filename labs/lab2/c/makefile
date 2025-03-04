CFLAGS += -fsanitize=thread -g
LDFLAGS += -fsanitize=thread

main:
	gcc $(CFLAGS) -o preflow preflow.c -O3 -pthread $(LDFLAGS)
#	./preflow < ../../data/railwayplanning/sample/1.in

	time sh check-solution.sh ./preflow		// for all
	@echo PASS all tests

#	./preflow < ../../data/tiny/0.in		// for one
clean:
	rm -f main *.o


