package ru.pet.project.shulzhenko.online.store.inventory.service.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.grpc.server.service.GrpcService;
import ru.pet.project.shulzhenko.grpc.GrpcProductsRequest;
import ru.pet.project.shulzhenko.grpc.GrpcProductsResponse;
import ru.pet.project.shulzhenko.grpc.ProductServiceGrpc;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;
import ru.pet.project.shulzhenko.online.store.inventory.service.service.ProductService;

/**
 * Класс для работы с grpc сервисом
 */
@Log4j2
@GrpcService
@RequiredArgsConstructor
public class ProductGrpcService extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductService productService;

    /**
     * <p>Метод для получения списка продуктов и проверка доступности товара.</p>
     * <i><p>1. Получение с запроса списка UUID товаров, которые нужны для заказа</p></i>
     * <i><p>2. Получение товаров из репозитория по списку UUID, которые нужны для заказа</p></i>
     * <i><p>3. Формирование мапы uuid товара - товар</p></i>
     * <i><p>4. Для каждого продукта проверяем хватает ли товара на складе с учётом зарезервированного товара, если хватает, то обновляем кол-во зарезервированного товара, иначе формируем ошибку</p></i>
     * <i><p>5. Проверяем флаг, если ошибки были, то формируем ответ с ошибкой и кидаем ProductException</p></i>
     * <i><p>6. Если ошибок не было, то обновляем модифицированные товары и базе</p></i>
     * <i><p>7. Формирование ответа и отправка его</p></i>
     *
     * @param request          - объект запроса сгенерированный .proto
     * @param responseObserver - объект, через который сервер отправляет ответ клиенту
     */
    @Override
    public void checkAvailability(GrpcProductsRequest request, StreamObserver<GrpcProductsResponse> responseObserver) {
        log.info(LogType.GETTING_LIST_PRODUCTS_BY_GRPC.getMessage());
        try {
            GrpcProductsResponse response = productService.reserveProducts(request);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (StatusRuntimeException e) {
            responseObserver.onError(e);
        } catch (Exception e) {
            log.error("Unexpected error in checkAvailability", e);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        }
    }
}