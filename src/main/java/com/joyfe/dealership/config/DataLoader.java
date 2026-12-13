package com.joyfe.dealership.config;

import com.joyfe.dealership.model.Car;
import com.joyfe.dealership.model.CarStatus;
import com.joyfe.dealership.model.Dealership;
import com.joyfe.dealership.model.DealershipType;
import com.joyfe.dealership.model.FuelType;
import com.joyfe.dealership.repository.CarRepository;
import com.joyfe.dealership.repository.DealershipRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Se ejecuta una vez al arrancar la aplicación y carga los datos de ejemplo.
// Como todo está en memoria, al reiniciar se vuelve a estos datos.
@Component
public class DataLoader implements CommandLineRunner {

    private final DealershipRepository dealershipRepository;
    private final CarRepository carRepository;

    public DataLoader(DealershipRepository dealershipRepository, CarRepository carRepository) {
        this.dealershipRepository = dealershipRepository;
        this.carRepository = carRepository;
    }

    @Override
    public void run(String... args) {
        // 5 concesionarios (ids 1 a 5). El 5 no tiene coches: sirve para probar el DELETE con 204
        Long madrid = save(new Dealership(null, "AutoMad Stock", "Madrid", 2025, DealershipType.USED, true));
        Long getafe = save(new Dealership(null, "Motor Sur Getafe", "Getafe", 2008, DealershipType.MULTIBRAND, true));
        Long toledo = save(new Dealership(null, "Toledo Wagen", "Toledo", 1996, DealershipType.NEW, true));
        Long alcala = save(new Dealership(null, "Eco Drive Alcalá", "Alcalá de Henares", 2019, DealershipType.NEW, true));
        save(new Dealership(null, "Clásicos Leganés", "Leganés", 1989, DealershipType.USED, false));

        // 10 coches (ids 1 a 10)
        carRepository.save(new Car(null, "Seat", "León", FuelType.DIESEL, 2019, 13900, 68000, CarStatus.AVAILABLE, madrid));
        carRepository.save(new Car(null, "Volkswagen", "Golf", FuelType.GASOLINE, 2020, 17500, 45000, CarStatus.RESERVED, madrid));
        carRepository.save(new Car(null, "BMW", "Serie 1", FuelType.DIESEL, 2018, 15900, 92000, CarStatus.AVAILABLE, madrid));
        carRepository.save(new Car(null, "Toyota", "Corolla", FuelType.HYBRID, 2021, 19900, 38000, CarStatus.AVAILABLE, getafe));
        carRepository.save(new Car(null, "Renault", "Clio", FuelType.GASOLINE, 2017, 8900, 110000, CarStatus.SOLD, getafe));
        carRepository.save(new Car(null, "Kia", "Niro", FuelType.HYBRID, 2022, 24500, 21000, CarStatus.AVAILABLE, getafe));
        carRepository.save(new Car(null, "Volkswagen", "ID.3", FuelType.ELECTRIC, 2023, 29900, 9000, CarStatus.AVAILABLE, toledo));
        carRepository.save(new Car(null, "Audi", "A3", FuelType.GASOLINE, 2024, 32900, 5000, CarStatus.AVAILABLE, toledo));
        carRepository.save(new Car(null, "Tesla", "Model 3", FuelType.ELECTRIC, 2022, 31500, 40000, CarStatus.AVAILABLE, alcala));
        carRepository.save(new Car(null, "Hyundai", "Kona", FuelType.ELECTRIC, 2023, 27900, 15000, CarStatus.RESERVED, alcala));
    }

    private Long save(Dealership dealership) {
        return dealershipRepository.save(dealership).id();
    }
}
