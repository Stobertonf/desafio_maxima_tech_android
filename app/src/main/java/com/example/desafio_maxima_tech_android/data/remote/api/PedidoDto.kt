import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PedidosApi {
    @GET("clientes/{clienteId}/pedidos")
    suspend fun getPedidos(@Path("clienteId") clienteId: Long): List<PedidoDto>

    @GET("pedidos/busca")
    suspend fun getPedidoPorNumero(@Query("rca") rca: String): PedidoDto?
}
