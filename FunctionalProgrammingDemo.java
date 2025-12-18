import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

public class FunctionalProgrammingDemo {
    
    
    static class Product {
        private String name;
        private double price;
        private int quantity;
        private String category;
        
        public Product(String name, double price, int quantity, String category) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
            this.category = category;
        }
        
        public String getName() { return name; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public String getCategory() { return category; }
        
        public double getTotalValue() { return price * quantity; }
        
        @Override
        public String toString() {
            return String.format("%s (%.2f x %d = %.2f) [%s]", 
                name, price, quantity, getTotalValue(), category);
        }
    }
    
    public static void main(String[] args) {
        
        
        List<Product> products = Arrays.asList(
            new Product("Laptop", 1200.0, 5, "Electronics"),
            new Product("Phone", 800.0, 10, "Electronics"),
            new Product("Book", 20.0, 50, "Education"),
            new Product("Chair", 150.0, 15, "Furniture"),
            new Product("Table", 300.0, 8, "Furniture"),
            new Product("Pen", 2.0, 200, "Office"),
            new Product("Notebook", 5.0, 100, "Office"),
            new Product("Monitor", 400.0, 12, "Electronics")
        );
        
        System.out.println("=== Демонстрація власного функціонального інтерфейсу ===\n");
        
        
        DataTransformer<Product, Double> priceExtractor = 
            product -> product.getPrice();
        
        DataTransformer<Product, String> nameTransformer = 
            product -> "Product: " + product.getName();
        
        
        DataTransformer<Product, Double> totalValueExtractor = 
            Product::getTotalValue; 
        
        DataTransformer<Product, String> toStringTransformer = 
            DataTransformer.toStringTransformer(); 
        
        
        DataTransformer<Integer, Integer> compareToFive = 
            DataTransformer.compareToTransformer(5);
        
        System.out.println("Ціна ноутбука: " + priceExtractor.transform(products.get(0)));
        System.out.println("Загальна вартість телефонів: " + 
            totalValueExtractor.transform(products.get(1)));
        System.out.println("Порівняння числа 3 з 5: " + 
            compareToFive.transform(3));
        
        System.out.println("\n=== Конвеєр обробки колекції ===\n");
        
        
        
        Predicate<Product> expensiveFilter = p -> p.getPrice() > 100;
        Predicate<Product> electronicsFilter = p -> "Electronics".equals(p.getCategory());
        Predicate<Product> combinedFilter = expensiveFilter.and(electronicsFilter);
        
        
        Function<Product, String> productToName = Product::getName;
        Function<String, String> addPrefix = name -> "ITEM: " + name;
        
        
        Consumer<String> printConsumer = System.out::println;
        Consumer<String> uppercaseConsumer = s -> System.out.println(s.toUpperCase());
        Consumer<String> combinedConsumer = printConsumer.andThen(uppercaseConsumer);
        
        System.out.println("Дорогі електронні товари:");
        products.stream()
            .filter(combinedFilter)
            .map(productToName)
            .map(addPrefix)
            .forEach(printConsumer);
        
        
        System.out.println("\nЗагальна вартість всіх товарів: " +
            products.stream()
                .mapToDouble(Product::getTotalValue)
                .sum());
        
        System.out.println("\nТовари по категоріях:");
        products.stream()
            .collect(Collectors.groupingBy(
                Product::getCategory,
                Collectors.summingDouble(Product::getTotalValue)
            ))
            .forEach((category, total) -> 
                System.out.printf("%s: %.2f%n", category, total));
        
        System.out.println("\n=== Композиція функцій ===\n");
        
        
        Function<Integer, Integer> multiplyBy2 = x -> x * 2;
        Function<Integer, Integer> add10 = x -> x + 10;
        Function<Integer, Integer> square = x -> x * x;
        
        
        Function<Integer, Integer> multiplyThenAdd = multiplyBy2.andThen(add10);
        
        
        Function<Integer, Integer> addThenMultiply = multiplyBy2.compose(add10);
        
        int number = 5;
        System.out.println("Початкове число: " + number);
        System.out.println("multiplyBy2.andThen(add10): " + multiplyThenAdd.apply(number));
        System.out.println("multiplyBy2.compose(add10): " + addThenMultiply.apply(number));
        

        Function<Integer, Integer> complexFunction1 = square.andThen(multiplyBy2).andThen(add10);
        
        
        Function<Integer, Integer> complexFunction2 = multiplyBy2.andThen(square).andThen(add10);
        
        System.out.println("\nДемонстрація впливу порядку композиції:");
        System.out.println("square.andThen(multiplyBy2).andThen(add10): " + 
            complexFunction1.apply(number));
        System.out.println("Обчислення: (5² = 25) * 2 = 50 + 10 = 60");
        
        System.out.println("\nmultiplyBy2.andThen(square).andThen(add10): " + 
            complexFunction2.apply(number));
        System.out.println("Обчислення: (5 * 2 = 10)² = 100 + 10 = 110");
        
        System.out.println("\n=== Тестування продуктивності ===\n");
        performanceComparison();
    }
    
   
    private static void performanceComparison() {
        
        List<Integer> numbers = new ArrayList<>();
        Random random = new Random();
        for (int i = 0; i < 10000; i++) {
            numbers.add(random.nextInt(1000));
        }
        
        
        long startTime = System.nanoTime();
        
        List<Integer> result1 = numbers.stream()
            .filter(n -> n > 500)                    
            .map(n -> n * 2)                         
            .sorted()                                
            .collect(Collectors.toList());           
        
        long sequentialTime = System.nanoTime() - startTime;
        
        
        startTime = System.nanoTime();
        
        List<Integer> result2 = numbers.parallelStream()
            .filter(n -> n > 500)                    
            .map(n -> n * 2)                         
            .sorted()                                
            .collect(Collectors.toList());           
        
        long parallelTime = System.nanoTime() - startTime;
        
        System.out.println("Результати тесту продуктивності (10 000 елементів):");
        System.out.printf("Послідовна обробка: %,d наносекунд%n", sequentialTime);
        System.out.printf("Паралельна обробка: %,d наносекунд%n", parallelTime);
        System.out.printf("Прискорення: %.2f разів%n", 
            (double) sequentialTime / parallelTime);
        
        
        System.out.println("\nКоментар:");
        System.out.println("1. Паралельна обробка зазвичай швидша для великих наборів даних");
        System.out.println("2. Для малих наборів накладні витрати на створення потоків");
        System.out.println("   можуть перевищувати виграш у продуктивності");
        System.out.println("3. Ефективність паралельної обробки залежить від:");
        System.out.println("   - Кількості ядер процесора");
        System.out.println("   - Складності операцій");
        System.out.println("   - Розміру колекції");
    }
}