package com.myquiz.app;

import java.util.ArrayList;
import java.util.List;

public class DsQuestions {
    private static Question n(String t, String c, String a, String b, String d, String e) {
        return Q.make("Data Structure", t, c, a, b, d, e);
    }

    public static List<Question> all() {
        List<Question> l = new ArrayList<>();
        l.add(n("Which data structure follows LIFO?", "Stack", "Queue", "Array", "Tree", "Last In First Out: the last pushed item is popped first."));
        l.add(n("Which data structure follows FIFO?", "Queue", "Stack", "Tree", "Graph", "First In First Out: the first inserted item leaves first."));
        l.add(n("Insertion in a stack is called", "Push", "Pop", "Enqueue", "Insert at rear", "Pop removes the top element."));
        l.add(n("Stack overflow occurs when", "Pushing onto a full stack", "Popping from an empty stack", "The stack is empty", "The stack has one item", "Underflow is popping from an empty stack."));
        l.add(n("Which operation removes an element from a queue?", "Dequeue", "Push", "Enqueue", "Peek", "Dequeue removes from the front."));
        l.add(n("The postfix form of A+B is", "AB+", "+AB", "A+B", "BA-", "Operators come after the operands."));
        l.add(n("The prefix form of A+B is", "+AB", "AB+", "A+B", "B+A", "Operators come before the operands."));
        l.add(n("Which data structure is used to convert infix to postfix?", "Stack", "Queue", "Tree", "Heap", "Operators are held in a stack by precedence."));
        l.add(n("Which data structure is used for parentheses matching?", "Stack", "Queue", "Graph", "Hash table", "Push opening brackets, pop on closing ones."));
        l.add(n("Which data structure is used in BFS?", "Queue", "Stack", "Heap", "Array only", "BFS visits level by level."));
        l.add(n("Which data structure is used in DFS?", "Stack", "Queue", "Heap", "Hash table", "DFS goes deep using a stack or recursion."));
        l.add(n("A circular queue avoids", "Wasted space at the front", "Overflow in all cases", "Use of pointers", "Use of arrays", "The rear wraps around to reuse free slots."));
        l.add(n("A deque allows insertion and deletion", "At both ends", "At the front only", "At the rear only", "In the middle only", "Deque means double-ended queue."));
        l.add(n("In a priority queue, elements are removed by", "Priority", "Arrival order only", "Alphabetical order", "Random order", "The highest priority element is served first."));
        l.add(n("A singly linked list node contains", "Data and a next pointer", "Data only", "Two data fields", "Only a pointer to previous", "A doubly linked list also has a prev pointer."));
        l.add(n("Insertion at the head of a linked list takes", "O(1)", "O(n)", "O(log n)", "O(n^2)", "Only a few pointers change."));
        l.add(n("Access to an array element by index takes", "O(1)", "O(n)", "O(log n)", "O(n log n)", "Address = base + index x size."));
        l.add(n("The maximum number of nodes at level i of a binary tree (root level 0) is", "2^i", "2i", "i^2", "2^(i+1)", "Each node has at most two children."));
        l.add(n("Inorder traversal of a BST gives", "Sorted order", "Reverse order", "Random order", "Level order", "Left, root, right visits keys in ascending order."));
        l.add(n("Preorder traversal order is", "Root, Left, Right", "Left, Root, Right", "Left, Right, Root", "Right, Root, Left", "The root is visited first."));
        l.add(n("Postorder traversal order is", "Left, Right, Root", "Root, Left, Right", "Left, Root, Right", "Root, Right, Left", "The root is visited last."));
        l.add(n("A tree with n nodes has how many edges?", "n - 1", "n", "n + 1", "2n", "Every node except the root has one parent edge."));
        l.add(n("A complete graph with n vertices has how many edges?", "n(n-1)/2", "n^2", "n-1", "2n", "Every pair of vertices is connected."));
        l.add(n("The balance factor of an AVL tree node is", "-1, 0 or 1", "0 only", "Any integer", "2 only", "Otherwise rotations are needed."));
        l.add(n("In a min-heap, the root is", "The smallest element", "The largest element", "The median", "Random", "Every parent is smaller than its children."));
        l.add(n("In a max-heap, the root is", "The largest element", "The smallest element", "The median", "The last leaf", "Heap sort uses a max-heap."));
        l.add(n("Which algorithm finds the shortest path from a source in a weighted graph?", "Dijkstra's algorithm", "Prim's algorithm", "Kruskal's algorithm", "Binary search", "It needs non-negative weights."));
        l.add(n("Which of these finds a minimum spanning tree?", "Kruskal's algorithm", "Dijkstra's algorithm", "Bubble sort", "Binary search", "Prim's algorithm also does this."));
        l.add(n("Bubble sort has worst-case time complexity", "O(n^2)", "O(n log n)", "O(n)", "O(log n)", "It repeatedly swaps adjacent elements."));
        l.add(n("Merge sort has time complexity", "O(n log n)", "O(n^2)", "O(n)", "O(log n)", "It divides the list and merges sorted halves."));
        l.add(n("Quick sort worst-case time complexity is", "O(n^2)", "O(n log n)", "O(n)", "O(log n)", "It occurs with poor pivot choices like an already sorted array."));
        l.add(n("Binary search requires the data to be", "Sorted", "Unsorted", "In a linked list", "Duplicate free", "It halves the search range each step."));
        l.add(n("Binary search time complexity is", "O(log n)", "O(n)", "O(n^2)", "O(1)", "The range shrinks by half every step."));
        l.add(n("Linear search worst-case time complexity is", "O(n)", "O(log n)", "O(1)", "O(n^2)", "Every element may need to be checked."));
        l.add(n("Which sorting algorithm is stable?", "Merge sort", "Quick sort", "Heap sort", "Selection sort", "Equal elements keep their original order."));
        l.add(n("Hashing maps keys to", "Array indexes", "Files", "Pointers only", "Bits only", "A hash function computes the index."));
        l.add(n("A hash collision occurs when", "Two keys map to the same index", "The table is empty", "A key is missing", "The array is sorted", "It is resolved by chaining or probing."));
        l.add(n("Separate chaining resolves collisions using", "Linked lists", "Stacks", "Trees only", "Deleting keys", "Each slot holds a list of keys."));
        l.add(n("Linear probing resolves collisions by", "Checking the next slots in order", "Using a linked list", "Deleting the old key", "Resizing only", "It is a type of open addressing."));
        l.add(n("Big-O notation describes", "Upper bound of growth rate", "Exact running time", "Memory address", "Compiler speed", "It describes how time grows with input size."));
        l.add(n("Tower of Hanoi with n disks needs how many moves?", "2^n - 1", "2^n", "n^2", "n!", "It is solved recursively."));
        l.add(n("Recursion uses which memory structure internally?", "Call stack", "Queue", "Heap tree", "Hash table", "Each call adds a stack frame."));
        l.add(n("The height of a tree with only a root node is", "0", "1", "2", "-1", "Height counts edges on the longest path to a leaf."));
        l.add(n("A full binary tree is one where", "Every node has 0 or 2 children", "Every node has 1 child", "All leaves are at one level only", "Nodes have 3 children", "No node has exactly one child."));
        l.add(n("Adjacency matrix of a graph with n vertices has size", "n x n", "n", "2n", "n x 2", "Cell (i, j) shows an edge between i and j."));
        l.add(n("Selection sort works by", "Repeatedly choosing the minimum element", "Dividing in halves", "Using a heap", "Hashing keys", "The minimum goes to the sorted part each pass."));
        l.add(n("Insertion sort is efficient for", "Nearly sorted data", "Very large random data", "Only strings", "Only negative numbers", "Its best case is O(n)."));
        l.add(n("Which data structure is used for CPU scheduling queues?", "Queue", "Stack", "Binary tree", "Hash map", "Processes wait in a ready queue."));
        l.add(n("Which data structure is used for the undo operation?", "Stack", "Queue", "Graph", "Heap", "The latest action is undone first."));
        l.add(n("A linear data structure is", "Array", "Tree", "Graph", "Heap", "Elements are arranged sequentially."));
        return l;
    }
}
