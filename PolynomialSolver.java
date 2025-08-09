import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.util.*;

public class PolynomialSolver {
    
    public static void main(String[] args) {
        try {
            // Read and parse JSON data
            ObjectMapper mapper = new ObjectMapper();
            JsonNode testCases = mapper.readTree(new File("data.json"));
            
            // Process each test case
            for (int i = 0; i < testCases.size(); i++) {
                JsonNode testCase = testCases.get(i);
                System.out.println("Test Case " + (i + 1) + ":");
                
                // Extract keys
                JsonNode keys = testCase.get("keys");
                int n = keys.get("n").asInt();
                int k = keys.get("k").asInt();
                
                System.out.println("n = " + n + ", k = " + k);
                
                // Extract points
                List<Point> points = new ArrayList<>();
                Iterator<String> fieldNames = testCase.fieldNames();
                
                while (fieldNames.hasNext()) {
                    String fieldName = fieldNames.next();
                    if (!fieldName.equals("keys")) {
                        JsonNode point = testCase.get(fieldName);
                        int x = Integer.parseInt(fieldName);
                        int base = Integer.parseInt(point.get("base").asText());
                        String value = point.get("value").asText();
                        
                        // Convert value from given base to decimal
                        BigInteger y = new BigInteger(value, base);
                        points.add(new Point(x, y));
                        
                        System.out.println("Point: (" + x + ", " + y + ") [base " + base + ": " + value + "]");
                    }
                }
                
                // Use only first k points for interpolation
                List<Point> selectedPoints = points.subList(0, Math.min(k, points.size()));
                
                // Calculate constant term using Lagrange interpolation
                BigInteger constantTerm = lagrangeInterpolation(selectedPoints, 0);
                
                System.out.println("Constant term (c): " + constantTerm);
                System.out.println("---");
            }
            
        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
        }
    }
    
    /**
     * Lagrange interpolation to find f(x) for given points
     * @param points List of points (x, y)
     * @param x The x value to evaluate the polynomial at
     * @return The value of the polynomial at x
     */
    public static BigInteger lagrangeInterpolation(List<Point> points, int x) {
        BigInteger result = BigInteger.ZERO;
        int n = points.size();
        
        for (int i = 0; i < n; i++) {
            BigInteger term = points.get(i).y;
            
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    // Calculate (x - x_j) / (x_i - x_j)
                    BigInteger numerator = BigInteger.valueOf(x - points.get(j).x);
                    BigInteger denominator = BigInteger.valueOf(points.get(i).x - points.get(j).x);
                    
                    term = term.multiply(numerator).divide(denominator);
                }
            }
            
            result = result.add(term);
        }
        
        return result;
    }
    
    /**
     * Alternative implementation using floating point for verification
     */
    public static double lagrangeInterpolationDouble(List<Point> points, double x) {
        double result = 0.0;
        int n = points.size();
        
        for (int i = 0; i < n; i++) {
            double term = points.get(i).y.doubleValue();
            
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    term *= (x - points.get(j).x) / (double)(points.get(i).x - points.get(j).x);
                }
            }
            
            result += term;
        }
        
        return result;
    }
    
    /**
     * Class to represent a point (x, y)
     */
    static class Point {
        int x;
        BigInteger y;
        
        Point(int x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
        
        @Override
        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }
}