//! Tarjan's algorithm for strongly connected components (SCCs).
//!
//! A graph is given as `succ[i]` = the nodes node `i` points to. An SCC is a
//! set of nodes that can all reach each other, i.e. a cycle (or a single node).
//! Written with an explicit work list instead of recursion, so the analysis
//! itself cannot overflow the stack on a large crate.

/// All SCCs of the graph. Each SCC is a list of node indices.
pub fn tarjan(succ: &[Vec<usize>]) -> Vec<Vec<usize>> {
    const UNVISITED: usize = usize::MAX;
    let n = succ.len();
    let mut index = vec![UNVISITED; n]; // order in which nodes were first visited
    let mut low = vec![0; n]; // smallest index reachable from the node
    let mut on_stack = vec![false; n];
    let mut stack = Vec::new();
    let mut sccs = Vec::new();
    let mut counter = 0;

    for root in 0..n {
        if index[root] != UNVISITED {
            continue;
        }
        // work list of (node, position of the next successor to look at)
        let mut work = vec![(root, 0)];
        index[root] = counter;
        low[root] = counter;
        counter += 1;
        stack.push(root);
        on_stack[root] = true;

        while let Some(top) = work.last_mut() {
            let (v, pos) = *top;
            if let Some(&w) = succ[v].get(pos) {
                top.1 += 1;
                if index[w] == UNVISITED {
                    // first visit of w: descend
                    index[w] = counter;
                    low[w] = counter;
                    counter += 1;
                    stack.push(w);
                    on_stack[w] = true;
                    work.push((w, 0));
                } else if on_stack[w] {
                    low[v] = low[v].min(index[w]);
                }
            } else {
                // all successors of v done: return to the parent
                work.pop();
                if let Some(&(parent, _)) = work.last() {
                    low[parent] = low[parent].min(low[v]);
                }
                if low[v] == index[v] {
                    // v is the root of an SCC: pop it off the stack
                    let mut scc = Vec::new();
                    loop {
                        let w = stack.pop().unwrap();
                        on_stack[w] = false;
                        scc.push(w);
                        if w == v {
                            break;
                        }
                    }
                    sccs.push(scc);
                }
            }
        }
    }
    sccs
}

/// Is this SCC a real cycle? (several nodes, or one node that points to itself)
pub fn is_cycle(scc: &[usize], succ: &[Vec<usize>]) -> bool {
    scc.len() > 1 || succ[scc[0]].contains(&scc[0])
}
