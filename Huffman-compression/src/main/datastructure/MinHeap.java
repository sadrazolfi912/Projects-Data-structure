package datastructure;
import java.util.*;

// Implements a binary min-heap for Huffman tree construction.
public final class MinHeap<T>{private final List<T> a=new ArrayList<>();private final Comparator<T> cmp;public MinHeap(Comparator<T> c){cmp=c;}public int size(){return a.size();}public void add(T x){a.add(x);int i=a.size()-1;while(i>0){int p=(i-1)/2;if(cmp.compare(a.get(p),a.get(i))<=0)break;swap(i,p);i=p;}}public T remove(){if(a.isEmpty())throw new NoSuchElementException();T out=a.get(0),last=a.remove(a.size()-1);if(!a.isEmpty()){a.set(0,last);int i=0;while(true){int l=i*2+1,r=l+1,m=i;if(l<a.size()&&cmp.compare(a.get(l),a.get(m))<0)m=l;if(r<a.size()&&cmp.compare(a.get(r),a.get(m))<0)m=r;if(m==i)break;swap(i,m);i=m;}}return out;}private void swap(int i,int j){T t=a.get(i);a.set(i,a.get(j));a.set(j,t);}}
