import java.util.ArrayList;
import java.util.List;


public class Main {
    public static void main(String[] args) {

        Order order = new Order();
        order.addItem("Ноутбук", 1, 350000);
        order.addItem("Мышь", 2, 5000);

        order.setPayment(new CreditCardPayment());
        order.setDelivery(new CourierDelivery());

        DiscountCalculator discountCalculator = new DiscountCalculator();
        discountCalculator.addDiscount(new PercentageDiscount(10));
        discountCalculator.addDiscount(new FixedDiscount(10000));

        double total = order.getTotalPrice();
        double finalPrice = discountCalculator.calculate(total);

        INotification notification = new EmailNotification();
        notification.sendNotification("Ваш заказ оформлен. Сумма к оплате: " + finalPrice);

        order.processOrder(finalPrice);
    }
}


class Order {
    private List<OrderItem> items = new ArrayList<>();
    private IPayment payment;
    private IDelivery delivery;

    public void addItem(String name, int quantity, double price) {
        items.add(new OrderItem(name, quantity, price));
    }

    public double getTotalPrice() {
        return items.stream()
                .mapToDouble(OrderItem::getTotalPrice)
                .sum();
    }

    public void setPayment(IPayment payment) {
        this.payment = payment;
    }

    public void setDelivery(IDelivery delivery) {
        this.delivery = delivery;
    }

    public void processOrder(double amount) {
        payment.processPayment(amount);
        delivery.deliverOrder(this);
    }
}

class OrderItem {
    private String name;
    private int quantity;
    private double price;

    public OrderItem(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public double getTotalPrice() {
        return quantity * price;
    }
}


interface IPayment {
    void processPayment(double amount);
}

class CreditCardPayment implements IPayment {
    @Override
    public void processPayment(double amount) {
        System.out.println("Оплата картой: " + amount);
    }
}

class PayPalPayment implements IPayment {
    @Override
    public void processPayment(double amount) {
        System.out.println("Оплата через PayPal: " + amount);
    }
}

class BankTransferPayment implements IPayment {
    @Override
    public void processPayment(double amount) {
        System.out.println("Банковский перевод: " + amount);
    }
}


interface IDelivery {
    void deliverOrder(Order order);
}

class CourierDelivery implements IDelivery {
    @Override
    public void deliverOrder(Order order) {
        System.out.println("Доставка курьером");
    }
}

class PostDelivery implements IDelivery {
    @Override
    public void deliverOrder(Order order) {
        System.out.println("Доставка почтой");
    }
}

class PickUpPointDelivery implements IDelivery {
    @Override
    public void deliverOrder(Order order) {
        System.out.println("Самовывоз из пункта выдачи");
    }
}


interface INotification {
    void sendNotification(String message);
}

class EmailNotification implements INotification {
    @Override
    public void sendNotification(String message) {
        System.out.println("EMAIL: " + message);
    }
}

class SmsNotification implements INotification {
    @Override
    public void sendNotification(String message) {
        System.out.println("SMS: " + message);
    }
}


interface Discount {
    double apply(double total);
}

class PercentageDiscount implements Discount {
    private double percent;

    public PercentageDiscount(double percent) {
        this.percent = percent;
    }

    @Override
    public double apply(double total) {
        return total - (total * percent / 100);
    }
}

class FixedDiscount implements Discount {
    private double amount;

    public FixedDiscount(double amount) {
        this.amount = amount;
    }

    @Override
    public double apply(double total) {
        return Math.max(0, total - amount);
    }
}

class DiscountCalculator {
    private List<Discount> discounts = new ArrayList<>();

    public void addDiscount(Discount discount) {
        discounts.add(discount);
    }

    public double calculate(double total) {
        double result = total;
        for (Discount discount : discounts) {
            result = discount.apply(result);
        }
        return result;
    }
}
