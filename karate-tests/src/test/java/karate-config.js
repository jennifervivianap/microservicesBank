function fn() {
    var env = karate.env || 'dev';
    
    var config = {
        baseUrl: 'http://localhost:8080',
        httpClient: {
            readTimeout: 30000
        }
    };
    
    karate.configure('connectTimeout', 10000);
    karate.configure('readTimeout', 30000);
    karate.configure('logPrettyRequest', true);
    karate.configure('logPrettyResponse', true);
    
    karate.log('Karate tests running against: ' + config.baseUrl + ' (env: ' + env + ')');
    
    return config;
}
