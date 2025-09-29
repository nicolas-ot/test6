import org.Mockito.mock;

public class Main {
    public static void main(String[] args) {

        assertThat
        public void can_verify_on_mock_after_assert_arg_tesst() throws Exception {
            then(this.client).should().executeOpen(any(HttpHost.class), assertArg((ThrowingConsumer<HttpPost>) (request) -> {
                assertThat(request).isInstanceOf(HttpPost.class);
                assertThat(request.getUri()).isEqualTo(this.uri);
                assertThat(request.getFirstHeader(HttpHeaders.CONTENT_TYPE)).isNull();
                assertThat(request.getFirstHeader(HttpClientTransport.REGISTRY_AUTH_HEADER)).isNull();
                assertThat(response.getContent()).isSameAs(this.content);
            }), isNull());
        }
    }
}