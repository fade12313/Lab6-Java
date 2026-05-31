/*
 * Лабораторна робота №6 — Наслідування та поліморфізм у Java
 * Залікова книжка: 5601
 *   C13 = 5601 % 13 = 11  -> варіант 11:
 *         завантажити фургон певного обсягу вантажем на певну суму з різних
 *         сортів кави в різних фізичних станах (зерно, мелена, розчинна в
 *         банках і пакетиках) з урахуванням обсягу разом з упаковкою;
 *         відсортувати товари за співвідношенням ціни й ваги; знайти товар,
 *         що відповідає заданому діапазону якості кави.
 *
 * Усі класи розміщені в одному файлі. Код відповідає Java Code Conventions
 * та задокументований Javadoc-коментарями.
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/* ============================================================================
 *                          ВЛАСНІ ВИКЛЮЧНІ СИТУАЦІЇ
 * ========================================================================== */

/**
 * Базовий (перевірюваний) виняток, що сигналізує про неможливість завантажити
 * товар у фургон. Слугує спільним предком для більш конкретних винятків.
 */
class VanLoadingException extends Exception {
  public VanLoadingException(String message) {
    super(message);
  }
}

/**
 * Виняток, що виникає при перевищенні максимального обсягу фургона.
 */
class VanVolumeExceededException extends VanLoadingException {
  public VanVolumeExceededException(String message) {
    super(message);
  }
}

/**
 * Виняток, що виникає при перевищенні виділеної на завантаження суми (бюджету).
 */
class BudgetExceededException extends VanLoadingException {
  public BudgetExceededException(String message) {
    super(message);
  }
}

/* ============================================================================
 *                            УЗАГАЛЬНЕНИЙ КЛАС
 * ========================================================================== */

/**
 * Абстрактний (узагальнений) клас, що описує сорт кави як товар.
 *
 * <p>Містить спільні для всіх видів кави характеристики: назву сорту, чисту
 * вагу, ціну, обсяг разом з упаковкою та показник якості. Конкретний фізичний
 * стан кави визначають класи-нащадки через поліморфний метод
 * {@link #getPhysicalState()}.
 */
abstract class Coffee {

  /** Назва сорту кави (наприклад, "Arabica Brazil"). */
  private final String sort;

  /** Чиста вага кави в кілограмах (без упаковки). */
  private final double weightKg;

  /** Ціна одиниці товару в гривнях. */
  private final double price;

  /** Обсяг товару разом з упаковкою в літрах. */
  private final double volumeLiters;

  /** Якість кави за шкалою від 0 до 100. */
  private final int quality;

  /**
   * Створює об'єкт кави з перевіркою коректності всіх параметрів.
   *
   * @param sort назва сорту; не може бути порожньою
   * @param weightKg чиста вага в кг; має бути додатною
   * @param price ціна в грн; не може бути від'ємною
   * @param volumeLiters обсяг з упаковкою в л; має бути додатним
   * @param quality якість у діапазоні [0; 100]
   * @throws IllegalArgumentException якщо будь-який параметр некоректний
   */
  protected Coffee(
      String sort, double weightKg, double price, double volumeLiters, int quality) {
    if (sort == null || sort.isBlank()) {
      throw new IllegalArgumentException("Назва сорту не може бути порожньою.");
    }
    if (weightKg <= 0) {
      throw new IllegalArgumentException("Вага має бути додатною: " + weightKg);
    }
    if (price < 0) {
      throw new IllegalArgumentException("Ціна не може бути від'ємною: " + price);
    }
    if (volumeLiters <= 0) {
      throw new IllegalArgumentException("Обсяг має бути додатним: " + volumeLiters);
    }
    if (quality < 0 || quality > 100) {
      throw new IllegalArgumentException("Якість має бути в діапазоні [0; 100]: " + quality);
    }
    this.sort = sort;
    this.weightKg = weightKg;
    this.price = price;
    this.volumeLiters = volumeLiters;
    this.quality = quality;
  }

  /**
   * Повертає опис фізичного стану кави. Поліморфний метод, реалізація якого
   * відрізняється для кожного класу-нащадка.
   *
   * @return текстовий опис фізичного стану
   */
  public abstract String getPhysicalState();

  /**
   * Обчислює співвідношення ціни до ваги (грн/кг) — критерій сортування товарів.
   *
   * @return ціна за один кілограм товару
   */
  public double getPriceToWeightRatio() {
    return price / weightKg;
  }

  public String getSort() {
    return sort;
  }

  public double getWeightKg() {
    return weightKg;
  }

  public double getPrice() {
    return price;
  }

  public double getVolumeLiters() {
    return volumeLiters;
  }

  public int getQuality() {
    return quality;
  }

  /**
   * Формує рядкове подання товару для виведення у звіт.
   *
   * @return відформатований опис кави
   */
  @Override
  public String toString() {
    return String.format(
        "%-22s | %-26s | %5.2f кг | %7.2f грн | %5.2f л | якість %3d | %7.2f грн/кг",
        sort,
        getPhysicalState(),
        weightKg,
        price,
        volumeLiters,
        quality,
        getPriceToWeightRatio());
  }
}

/* ============================================================================
 *                              КЛАСИ-НАЩАДКИ
 * ========================================================================== */

/**
 * Кава у зернах. Реалізує узагальнений клас {@link Coffee}.
 */
class BeanCoffee extends Coffee {

  /** Ступінь обсмаження зерна (наприклад, "середнє", "темне"). */
  private final String roastLevel;

  public BeanCoffee(
      String sort, double weightKg, double price, double volumeLiters, int quality,
      String roastLevel) {
    super(sort, weightKg, price, volumeLiters, quality);
    this.roastLevel = (roastLevel == null) ? "невідоме" : roastLevel;
  }

  @Override
  public String getPhysicalState() {
    return "зерно (обсмаж.: " + roastLevel + ")";
  }
}

/**
 * Мелена кава. Реалізує узагальнений клас {@link Coffee}.
 */
class GroundCoffee extends Coffee {

  /** Помел кави (наприклад, "тонкий", "середній", "грубий"). */
  private final String grindSize;

  public GroundCoffee(
      String sort, double weightKg, double price, double volumeLiters, int quality,
      String grindSize) {
    super(sort, weightKg, price, volumeLiters, quality);
    this.grindSize = (grindSize == null) ? "середній" : grindSize;
  }

  @Override
  public String getPhysicalState() {
    return "мелена (помел: " + grindSize + ")";
  }
}

/**
 * Розчинна кава в банках. Реалізує узагальнений клас {@link Coffee}.
 */
class InstantJarCoffee extends Coffee {

  /** Матеріал банки (наприклад, "скло", "жерсть"). */
  private final String jarMaterial;

  public InstantJarCoffee(
      String sort, double weightKg, double price, double volumeLiters, int quality,
      String jarMaterial) {
    super(sort, weightKg, price, volumeLiters, quality);
    this.jarMaterial = (jarMaterial == null) ? "скло" : jarMaterial;
  }

  @Override
  public String getPhysicalState() {
    return "розчинна в банці (" + jarMaterial + ")";
  }
}

/**
 * Розчинна кава в пакетиках. Реалізує узагальнений клас {@link Coffee}.
 */
class InstantPacketCoffee extends Coffee {

  /** Кількість пакетиків в упаковці. */
  private final int sachetCount;

  public InstantPacketCoffee(
      String sort, double weightKg, double price, double volumeLiters, int quality,
      int sachetCount) {
    super(sort, weightKg, price, volumeLiters, quality);
    if (sachetCount <= 0) {
      throw new IllegalArgumentException("Кількість пакетиків має бути додатною.");
    }
    this.sachetCount = sachetCount;
  }

  @Override
  public String getPhysicalState() {
    return "розчинна в пакетиках (" + sachetCount + " шт.)";
  }
}

/* ============================================================================
 *                       КЛАС-КОНТЕЙНЕР (МАСИВ ОБ'ЄКТІВ)
 * ========================================================================== */

/**
 * Фургон фіксованого обсягу, що завантажується кавою на обмежену суму.
 *
 * <p>Зберігає товари у масиві об'єктів {@link Coffee} та надає операції,
 * визначені варіантом завдання: завантаження з контролем обсягу й бюджету,
 * сортування за співвідношенням ціни й ваги та пошук товару за діапазоном
 * якості.
 */
class Van {

  /** Максимальний корисний обсяг фургона в літрах. */
  private final double maxVolumeLiters;

  /** Максимальна сума (бюджет) на завантаження в гривнях. */
  private final double maxBudget;

  /** Масив завантажених товарів. */
  private Coffee[] cargo;

  /** Поточна кількість товарів у фургоні. */
  private int size;

  /**
   * Створює фургон із заданими обмеженнями.
   *
   * @param maxVolumeLiters максимальний обсяг у літрах; має бути додатним
   * @param maxBudget максимальна сума завантаження; має бути додатною
   * @throws IllegalArgumentException якщо обмеження некоректні
   */
  public Van(double maxVolumeLiters, double maxBudget) {
    if (maxVolumeLiters <= 0) {
      throw new IllegalArgumentException("Обсяг фургона має бути додатним.");
    }
    if (maxBudget <= 0) {
      throw new IllegalArgumentException("Бюджет має бути додатним.");
    }
    this.maxVolumeLiters = maxVolumeLiters;
    this.maxBudget = maxBudget;
    this.cargo = new Coffee[4];
    this.size = 0;
  }

  /**
   * Завантажує товар у фургон з контролем обмежень за обсягом і бюджетом.
   *
   * @param item товар, який потрібно завантажити; не може бути {@code null}
   * @throws VanVolumeExceededException якщо буде перевищено обсяг фургона
   * @throws BudgetExceededException якщо буде перевищено бюджет
   * @throws IllegalArgumentException якщо товар дорівнює {@code null}
   */
  public void load(Coffee item) throws VanLoadingException {
    if (item == null) {
      throw new IllegalArgumentException("Не можна завантажити неіснуючий товар (null).");
    }
    if (getTotalVolume() + item.getVolumeLiters() > maxVolumeLiters) {
      throw new VanVolumeExceededException(
          String.format(
              "Перевищено обсяг фургона: вільно %.2f л, потрібно %.2f л.",
              maxVolumeLiters - getTotalVolume(), item.getVolumeLiters()));
    }
    if (getTotalPrice() + item.getPrice() > maxBudget) {
      throw new BudgetExceededException(
          String.format(
              "Перевищено бюджет: залишок %.2f грн, ціна товару %.2f грн.",
              maxBudget - getTotalPrice(), item.getPrice()));
    }
    ensureCapacity();
    cargo[size++] = item;
  }

  /** Збільшує внутрішній масив удвічі, якщо він заповнений. */
  private void ensureCapacity() {
    if (size == cargo.length) {
      cargo = Arrays.copyOf(cargo, cargo.length * 2);
    }
  }

  /**
   * @return сумарна вага всіх товарів у фургоні (кг)
   */
  public double getTotalWeight() {
    double sum = 0;
    for (int i = 0; i < size; i++) {
      sum += cargo[i].getWeightKg();
    }
    return sum;
  }

  /**
   * @return сумарний обсяг усіх товарів з упаковкою (л)
   */
  public double getTotalVolume() {
    double sum = 0;
    for (int i = 0; i < size; i++) {
      sum += cargo[i].getVolumeLiters();
    }
    return sum;
  }

  /**
   * @return сумарну вартість усіх товарів (грн)
   */
  public double getTotalPrice() {
    double sum = 0;
    for (int i = 0; i < size; i++) {
      sum += cargo[i].getPrice();
    }
    return sum;
  }

  /**
   * Сортує товари у фургоні за зростанням співвідношення ціни й ваги.
   */
  public void sortByPriceToWeightRatio() {
    Arrays.sort(
        cargo, 0, size, Comparator.comparingDouble(Coffee::getPriceToWeightRatio));
  }

  /**
   * Знаходить усі товари, якість яких потрапляє у заданий діапазон [min; max].
   *
   * @param minQuality нижня межа якості (включно)
   * @param maxQuality верхня межа якості (включно)
   * @return список товарів, що відповідають діапазону (можливо, порожній)
   * @throws IllegalArgumentException якщо діапазон некоректний
   */
  public List<Coffee> findByQualityRange(int minQuality, int maxQuality) {
    if (minQuality > maxQuality) {
      throw new IllegalArgumentException(
          "Нижня межа діапазону не може перевищувати верхню.");
    }
    List<Coffee> found = new ArrayList<>();
    for (int i = 0; i < size; i++) {
      int q = cargo[i].getQuality();
      if (q >= minQuality && q <= maxQuality) {
        found.add(cargo[i]);
      }
    }
    return found;
  }

  /**
   * Виводить у консоль повний перелік товарів та підсумкові показники.
   */
  public void printCargo() {
    if (size == 0) {
      System.out.println("  Фургон порожній.");
      return;
    }
    for (int i = 0; i < size; i++) {
      System.out.printf("  %2d. %s%n", i + 1, cargo[i]);
    }
    System.out.printf(
        "  --- Разом: вага %.2f кг, обсяг %.2f/%.2f л, вартість %.2f/%.2f грн ---%n",
        getTotalWeight(), getTotalVolume(), maxVolumeLiters, getTotalPrice(), maxBudget);
  }

  public int getSize() {
    return size;
  }
}

/* ============================================================================
 *                          ГОЛОВНИЙ КЛАС (ДЕМОНСТРАЦІЯ)
 * ========================================================================== */

/**
 * Виконавчий клас лабораторної роботи №6.
 *
 * <p>Демонструє роботу всієї ієрархії класів та класу-контейнера: завантаження
 * фургона, підрахунок підсумків, сортування за співвідношенням ціни й ваги та
 * пошук товару за діапазоном якості.
 */
public class Lab6 {

  /** Закритий конструктор: клас використовується лише як точка входу. */
  private Lab6() {}

  /**
   * Виконує основну логіку лабораторної роботи відповідно до варіанта 11.
   */
  public static void execute() {
    System.out.println("=== Лабораторна робота №6. Варіант 11 (фургон кави) ===\n");

    // Фургон обсягом 30 л із бюджетом 2000 грн.
    Van van = new Van(30.0, 2000.0);

    // Перелік товарів різних фізичних станів (поліморфізм у дії).
    Coffee[] catalogue = {
      new BeanCoffee("Arabica Brazil", 1.0, 420.0, 2.5, 92, "середнє"),
      new GroundCoffee("Robusta Vietnam", 0.5, 180.0, 1.2, 70, "тонкий"),
      new InstantJarCoffee("Gold Premium", 0.2, 260.0, 0.9, 85, "скло"),
      new InstantPacketCoffee("3-in-1 Mix", 0.4, 95.0, 1.0, 55, 20),
      new BeanCoffee("Ethiopia Yirgacheffe", 1.0, 650.0, 2.5, 98, "світле"),
      new GroundCoffee("Lavazza Crema", 0.25, 150.0, 0.7, 80, "середній")
    };

    // 1. Завантаження фургона з обробкою всіх виключних ситуацій.
    System.out.println("Завантаження фургона:");
    for (Coffee item : catalogue) {
      try {
        van.load(item);
        System.out.printf("  + завантажено: %s%n", item.getSort());
      } catch (VanVolumeExceededException e) {
        System.out.printf("  - пропущено %s (обсяг): %s%n", item.getSort(), e.getMessage());
      } catch (BudgetExceededException e) {
        System.out.printf("  - пропущено %s (бюджет): %s%n", item.getSort(), e.getMessage());
      } catch (VanLoadingException | IllegalArgumentException e) {
        System.out.printf("  - помилка для %s: %s%n", item.getSort(), e.getMessage());
      }
    }

    // 2. Підрахунок підсумкових показників.
    System.out.println("\nВміст фургона:");
    van.printCargo();

    // 3. Сортування за співвідношенням ціни й ваги.
    System.out.println("\nПісля сортування за співвідношенням ціни й ваги (грн/кг):");
    van.sortByPriceToWeightRatio();
    van.printCargo();

    // 4. Пошук товару за діапазоном якості.
    int minQuality = 80;
    int maxQuality = 95;
    System.out.printf(
        "%nПошук товарів з якістю в діапазоні [%d; %d]:%n", minQuality, maxQuality);
    List<Coffee> found = van.findByQualityRange(minQuality, maxQuality);
    if (found.isEmpty()) {
      System.out.println("  Товарів у заданому діапазоні не знайдено.");
    } else {
      for (Coffee c : found) {
        System.out.println("  * " + c);
      }
    }

    // 5. Демонстрація обробки помилкових даних під час створення об'єкта.
    System.out.println("\nДемонстрація обробки некоректних даних:");
    try {
      Coffee invalid = new BeanCoffee("Bad", -1.0, 100.0, 1.0, 50, "темне");
      van.load(invalid);
    } catch (IllegalArgumentException | VanLoadingException e) {
      System.out.println("  Перехоплено виняток: " + e.getMessage());
    }

    System.out.println("\n=== Роботу програми завершено успішно ===");
  }

  /**
   * Точка входу. Загортає виклик {@link #execute()} у блок обробки винятків.
   *
   * @param args аргументи командного рядка (не використовуються)
   */
  public static void main(String[] args) {
    try {
      execute();
    } catch (Exception e) {
      System.err.println("Помилка: " + e.getMessage());
      e.printStackTrace();
    }
  }
}
