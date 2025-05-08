import java.util.Scanner;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.LinkedList;

import java.io.*;

class Graph {

	int	s;
	int	t;
	int	n;
	int	m;
	Node	excess;		// list of nodes with excess preflow
	Node	node[];
	Edge	edge[];

	Graph(Node node[], Edge edge[])
	{
		this.node	= node;
		this.n		= node.length;
		this.edge	= edge;
		this.m		= edge.length;
	}

	void enter_excess(Node u)
	{
		if (u != node[s] && u != node[t]) {
			u.next = excess;
			excess = u;
		}
	}

	Node other(Edge a, Node u)
	{
		if (a.u == u)	
			return a.v;
		else
			return a.u;
	}

	void relabel(Node u)
	{
		u.h ++;
		enter_excess(u);
	}

	void push(Node u, Node v, Edge a)
	{
		int	d;

		if (u == a.u) {
			d = Math.min(u.e, a.c - a.f);
			a.f += d;
		} else {
			d = Math.min(u.e, a.c + a.f);
			a.f -= d;
		}

		u.e -= d;
		v.e += d;

		System.out.println("Pushing flow: " + d + " from " + u.i + " to " + v.i);

		if (u.e > 0) 
			enter_excess(u);
		if ( v.e == d)
			enter_excess(v);
	}
	class Nodework implements Runnable {
		Node s; // source node
		Node t; // sink node
		Node u;
		Node v;
		Edge a;
		ListIterator<Edge>	iter;
		int b;
		boolean r = false;
	
		public Nodework() {
		}
	
		@Override
		public void run() {
			while (true) {
				Node u;
		
				// Synchronize access to `excess`
				synchronized (this) {
					if (excess == null) 
						break; // No more nodes to process, exit loop
		
					u = excess;
					excess = u.next;
				}
		
				System.out.println("Processing node: " + u.i + " height: " + u.h + " excess: " + u.e);
		
				Edge a = null;
				Node v = null;
				int b = 0;
		
				Iterator<Edge> iter = u.adj.listIterator();
				while (iter.hasNext()) {
					a = iter.next();
					v = other(a, u);
					System.out.println("Processing edge: " + a.u.i + " " + a.v.i + " flow: " + a.f + " capacity: " + a.c);
				
						b = (u == a.u) ? 1 : -1;
		
					synchronized (a) {
						if (u.h > v.h && b * a.f < a.c) 
							break;
						else 								
							v = null;
					}
				}
		
				if (v != null) {
					synchronized (a) {
						push(u, v, a); // Synchronize modifications to edge flow
					}
				} else {
					synchronized (u) {
						relabel(u); // Synchronize node height updates
					}
				}
			}
		}
		
	}

	int preflow(int s, int t, int numThreads)
	{
		ListIterator<Edge>	iter;
		int			b;
		Edge		a;
		Node		u;
		Node		v;
		
		this.s = s;
		this.t = t;
		node[s].h = n;
		System.out.println("Source: " + s);
		System.out.println("Source height: " + node[s].h);

		iter = node[s].adj.listIterator();
		while (iter.hasNext()) {
			a = iter.next();

			node[s].e += a.c;

			push(node[s], other(a, node[s]), a);
		}

		
		Runnable[] runnables = new Runnable[numThreads];
		Thread[] threads = new Thread[numThreads];

		for (int i = 0; i < numThreads; i++) {
			runnables[i] = new Nodework();
			threads[i] = new Thread(runnables[i]);
			threads[i].start();
		}

		for (int i = 0; i < numThreads; i++) {
			try {
				threads[i].join();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}

		return node[t].e;
	}
}

class Node {
	int	h;
	int	e;
	int	i;
	Node	next;
	LinkedList<Edge>	adj;

	Node(int i)
	{
		this.i = i;
		adj = new LinkedList<Edge>();
	}
}

class Edge {
	Node	u;
	Node	v;
	int	f;
	int	c;

	Edge(Node u, Node v, int c)
	{
		this.u = u;
		this.v = v;
		this.c = c;
	}
}

class Preflow {
	public static void main(String args[])
	{
		double	begin = System.currentTimeMillis();
		Scanner s = new Scanner(System.in);
		int	n;
		int	m;
		int	i;
		int	u;
		int	v;
		int	c;
		int	f;
		Graph	g;

		n = s.nextInt();
		m = s.nextInt();
		s.nextInt();
		s.nextInt();
		Node[] node = new Node[n];
		Edge[] edge = new Edge[m];

		for (i = 0; i < n; i += 1)
			node[i] = new Node(i);

		for (i = 0; i < m; i += 1) {
			u = s.nextInt();
			v = s.nextInt();
			c = s.nextInt(); 
			edge[i] = new Edge(node[u], node[v], c);
			node[u].adj.addLast(edge[i]);
			node[v].adj.addLast(edge[i]);
		}
		s.close();

		g = new Graph(node, edge);
		f = g.preflow(0, n-1, 4);
		double	end = System.currentTimeMillis();
		System.out.println("t = " + (end - begin) / 1000.0 + " s");
		System.out.println("f = " + f);
	}
}
