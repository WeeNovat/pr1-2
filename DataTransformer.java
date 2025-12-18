import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;


public interface DataTransformer<T, R> {
    
   
    R transform(T input);
    
   
    default <V> DataTransformer<T, V> andThen(DataTransformer<? super R, ? extends V> after) {
        return (T input) -> after.transform(this.transform(input));
    }
    
   
    default <V> DataTransformer<V, R> compose(DataTransformer<? super V, ? extends T> before) {
        return (V input) -> this.transform(before.transform(input));
    }
    
   
    default DataTransformer<T, R> filterInput(Predicate<T> predicate) {
        return (T input) -> predicate.test(input) ? this.transform(input) : null;
    }
    
    
    static <T> DataTransformer<T, String> toStringTransformer() {
        return Object::toString;
    }
    
    
    static <T extends Comparable<T>> DataTransformer<T, Integer> compareToTransformer(T other) {
        return input -> input.compareTo(other);
    }
}