export const authConfig = {
    clientId: 'activity-oauth2-pkce-client',
    authorizationEndpoint: 'http://localhost:8050/realms/activity-application/protocol/openid-connect/auth',
    tokenEndpoint: 'http://localhost:8050/realms/activity-application/protocol/openid-connect/token',
    logoutEndpoint: 'http://localhost:8050/realms/activity-application/protocol/openid-connect/logout',
    redirectUri: 'http://localhost:5173',
    scope: 'openid profile roles email',
    onRefreshTokenExpire: (event) => event.logIn(),
  }