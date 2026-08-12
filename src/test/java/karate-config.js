function fn() {
  var env = karate.env || 'local';
  karate.log('karate.env =', env);

  var config = {
    env: env,
    baseUrl: 'http://localhost:8080'
  };

  if (env === 'ci') {
    config.baseUrl = 'http://localhost:8080';
  }

  return config;
}
