package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Binary Search Tree with traversal and search path recording for animation.
 */
public class CustomBST {
    public static final class TreeNode {
        public int value;
        public TreeNode left;
        public TreeNode right;

        TreeNode(int value) {
            this.value = value;
        }
    }

    private TreeNode root;
    private int size = 0;

    public boolean insert(int value) {
        if (root == null) {
            root = new TreeNode(value);
            size++;
            return true;
        }
        TreeNode curr = root;
        while (true) {
            if (value == curr.value) {
                return false;
            }
            if (value < curr.value) {
                if (curr.left == null) {
                    curr.left = new TreeNode(value);
                    size++;
                    return true;
                }
                curr = curr.left;
            } else {
                if (curr.right == null) {
                    curr.right = new TreeNode(value);
                    size++;
                    return true;
                }
                curr = curr.right;
            }
        }
    }

    public boolean delete(int value) {
        int before = size;
        root = deleteRec(root, value);
        return size < before;
    }

    private TreeNode deleteRec(TreeNode node, int value) {
        if (node == null) {
            return null;
        }
        if (value < node.value) {
            node.left = deleteRec(node.left, value);
        } else if (value > node.value) {
            node.right = deleteRec(node.right, value);
        } else {
            if (node.left == null && node.right == null) {
                size--;
                return null;
            }
            if (node.left == null) {
                size--;
                return node.right;
            }
            if (node.right == null) {
                size--;
                return node.left;
            }
            TreeNode successor = minNode(node.right);
            node.value = successor.value;
            node.right = deleteRec(node.right, successor.value);
        }
        return node;
    }

    private TreeNode minNode(TreeNode node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    /**
     * Returns the visited node values along the search path; last element equals target iff found.
     */
    public List<Integer> searchPath(int target) {
        List<Integer> path = new ArrayList<>();
        TreeNode curr = root;
        while (curr != null) {
            path.add(curr.value);
            if (target == curr.value) {
                break;
            }
            curr = target < curr.value ? curr.left : curr.right;
        }
        return path;
    }

    public boolean contains(int target) {
        List<Integer> path = searchPath(target);
        return !path.isEmpty() && path.get(path.size() - 1) == target;
    }

    public List<Integer> inorder() {
        List<Integer> res = new ArrayList<>();
        inorderRec(root, res);
        return res;
    }

    private void inorderRec(TreeNode node, List<Integer> res) {
        if (node == null) return;
        inorderRec(node.left, res);
        res.add(node.value);
        inorderRec(node.right, res);
    }

    public List<Integer> preorder() {
        List<Integer> res = new ArrayList<>();
        preorderRec(root, res);
        return res;
    }

    private void preorderRec(TreeNode node, List<Integer> res) {
        if (node == null) return;
        res.add(node.value);
        preorderRec(node.left, res);
        preorderRec(node.right, res);
    }

    public List<Integer> postorder() {
        List<Integer> res = new ArrayList<>();
        postorderRec(root, res);
        return res;
    }

    private void postorderRec(TreeNode node, List<Integer> res) {
        if (node == null) return;
        postorderRec(node.left, res);
        postorderRec(node.right, res);
        res.add(node.value);
    }

    public List<Integer> levelOrder() {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        CustomQueue<TreeNode> queue = new CustomQueue<>(Math.max(16, size + 2));
        queue.enqueue(root);
        while (!queue.isEmpty()) {
            TreeNode curr = queue.dequeue();
            res.add(curr.value);
            if (curr.left != null) queue.enqueue(curr.left);
            if (curr.right != null) queue.enqueue(curr.right);
        }
        return res;
    }

    public int height() {
        return heightRec(root);
    }

    private int heightRec(TreeNode node) {
        if (node == null) return 0;
        return 1 + Math.max(heightRec(node.left), heightRec(node.right));
    }

    public void clear() {
        root = null;
        size = 0;
    }

    public TreeNode getRoot() {
        return root;
    }

    public int size() {
        return size;
    }
}
