package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.repository.StoreRepository;
import com.example.LumiereSecrete.dto.StoreDto; // 💡 Новая зависимость для DTO
import org.springframework.stereotype.Service;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;

@Service
public class StoreServiceImpl implements StoreService {

    private final StoreRepository storeRepository;

    public StoreServiceImpl(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    @Override
    public String getRedirectUrl() {
        return "redirect:/stores";
    }

    @Override
    public List<Map<String, Object>> findAllStoresWithAddress() {
        return storeRepository.findAllStoresWithAddress();
    }

    @Override
    public List<Map<String, Object>> findAllAddresses() {
        return storeRepository.findAllAddresses();
    }

    @Override
    public Map<String, Object> findById(Integer id) throws EmptyResultDataAccessException {
        return storeRepository.findById(id);
    }

    // 🔄 Обновленный метод: Сохранение с использованием DTO
    // Это более современный подход, который поддерживает @Valid в контроллере.
    public void save(StoreDto storeDto) {
        // Передача данных из DTO в репозиторий
        storeRepository.save(
                storeDto.getId(),
                storeDto.getName(),
                storeDto.getAddressid(),
                storeDto.getBusinesshours()
        );
    }

    // 💡 Исходный метод: Оставлен для совместимости с интерфейсом (если требуется)
    @Override
    public void save(Integer id, String name, Integer addressid, String businesshours) {
        storeRepository.save(id, name, addressid, businesshours);
    }

    // ✅ Проверка ссылочной целостности перед удалением (Оценка "5")
    @Override
    public void delete(Integer id) throws IllegalStateException, EmptyResultDataAccessException {
        if (storeRepository.isReferenced(id)) {
            // Исключение, если магазин используется
            throw new IllegalStateException("Ошибка: Магазин ID " + id +
                    " используется в вариантах товаров и не может быть удален.");
        }
        storeRepository.deleteById(id);
    }

    @Override
    public Map<String, Object> getNewForm() {
        return storeRepository.getNewForm();
    }
}