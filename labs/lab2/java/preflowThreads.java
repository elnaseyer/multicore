import java.util.Scanner;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.LinkedList;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import java.io.*;

class GraphThreads {

	int	s;
	int	t;
	int	n;
	int	m;
	volatile NodeT excess;		// list of nodes with excess preflow
	NodeT node[];
	EdgeT edge[];

	GraphThreads(NodeT node[], EdgeT edge[])
	{
		this.node	= node;
		this.n		= node.length;
		this.edge	= edge;
		this.m		= edge.length;
	}

	synchronized void enter_excess(NodeT u)
	{
		//System.out.println("About to add node to excess: " + u.i);
		if (u != node[s] && u != node[t]) {
			u.next = excess;
			excess = u;
			//System.out.println("Now excess is: " + excess);
		}
	}

	synchronized NodeT leave_excess(){
		NodeT v;
		v = excess;
		if(v != null){
			excess = v.next;
		}
		return v;
	}

	NodeT other(EdgeT a, NodeT u)
	{
		if (a.u == u)	
			return a.v;
		else
			return a.u;
	}

	void relabel(NodeT u)
	{
		u.h += 1;
		enter_excess(u);
	}

	void push(NodeT u, NodeT v, EdgeT a)
	{
		int d;

		if (u == a.u) {
			d = Math.min(u.e, a.c - a.f);
			a.f += d;
		} else {
			d = Math.min(u.e, a.c + a.f);
			a.f -= d;
		}
	
		// System.out.println("pushing from: " + u.i + " to " + v.i + " with flow: " + d);
	
		u.e -= d;
		v.e += d;

		assert(d >= 0);
		assert(u.e >= 0);
		assert(Math.abs(a.f) < a.c);
		// System.out.println(u.i + ": " + u.e + ", " + v.i + ": " + v.e);
		if(u.e > 0){
			enter_excess(u);
		}

		if(v.e == d){
			enter_excess(v);
		}

		// System.out.println("Updated node " + v.i + " with " + d);
	}

	class Nodework extends Thread {
		NodeT s; // source node
		NodeT t; // sink node
		NodeT u;
		NodeT v;
		EdgeT a;
		ListIterator<EdgeT>	iter;
		int b;
		boolean r = false;
		int workload = 0;
	
		public Nodework(NodeT s, NodeT t){
			this.s = s;
			this.t = t;
		}
		
		public void run() {
			while ((u = leave_excess()) != null) {
				workload++;
				v = null;
				a = null;
				
				iter = u.adj.listIterator();
				
				while (iter.hasNext()) {
					a = iter.next();
					

					if(u == a.u) {
						v = a.v;
						b = 1;
					} else {
						v = a.u; 
						b = -1;
					}
				
					if(u.i < v.i){
						u.lock.lock();
						v.lock.lock();
					} else {
						v.lock.lock();
						u.lock.lock();
					}
					if(u.h > v.h && b * a.f < a.c){
						break;
					} else {
						u.lock.unlock();
						v.lock.unlock();
						v = null;
					}
				}
			
			if(v == null){
				relabel(u);
			} else {
				push(u,v,a);
				u.lock.unlock();
				v.lock.unlock();
			}
		}
	System.out.println(Thread.currentThread().getName() + " finished with workload: " + workload);	
	}
}

	int preflow(int s, int t, int nthread) {

		ListIterator<EdgeT>	iter;
		EdgeT			a;
		
		this.s = s;
		this.t = t;
		node[s].h = n;

		iter = node[s].adj.listIterator();
		while (iter.hasNext()) {
			a = iter.next();

			node[s].e += a.c;

			push(node[s], other(a, node[s]), a);
		}


		Nodework[] work = new Nodework[nthread];
		for (int i = 0; i < nthread; ++i)
			work[i] = new Nodework(node[s], node[t]);
		for (int i = 0; i < nthread; ++i)
			work[i].start();
		for (int i = 0; i < nthread; ++i) {
			try {
				work[i].join();
			} catch (Exception e) {
				System.out.println("" + e);
			}
		}
		return node[t].e;
	}
}

class NodeT {
	int	h;
	int	e;
	int	i;
	NodeT	next;
	LinkedList<EdgeT>	adj;
	ReentrantLock lock = new ReentrantLock();

	NodeT(int i)
	{
		this.i = i;
		adj = new LinkedList<EdgeT>();
	}
}

class EdgeT {
	NodeT	u;
	NodeT	v;
	int	f;
	int	c;

	EdgeT(NodeT u, NodeT v, int c)
	{
		this.u = u;
		this.v = v;
		this.c = c;
	}
}



class PreflowT {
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
		GraphThreads	g;

		n = s.nextInt();
		m = s.nextInt();
		s.nextInt();
		s.nextInt();
		NodeT[] node = new NodeT[n];
		EdgeT[] edge = new EdgeT[m];

		for (i = 0; i < n; i += 1)
			node[i] = new NodeT(i);

		for (i = 0; i < m; i += 1) {
			u = s.nextInt();
			v = s.nextInt();
			c = s.nextInt(); 
			edge[i] = new EdgeT(node[u], node[v], c);
			node[u].adj.addLast(edge[i]);
			node[v].adj.addLast(edge[i]);
		}
        s.close();
		g = new GraphThreads(node, edge);
		f = g.preflow(0, n-1, 4);
		double	end = System.currentTimeMillis();
		System.out.println("t = " + (end - begin) / 1000.0 + " s");
		System.out.println("f = " + f);
	}
	
}
