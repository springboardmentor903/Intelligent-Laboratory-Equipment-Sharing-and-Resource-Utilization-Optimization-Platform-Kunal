
import { Client } from '@stomp/stompjs';

let notificationClient = null;

function getWebSocketUrl() {
    const apiBase = (
        import.meta.env.VITE_API_BASE_URL ||
        'http://localhost:8080/api'
    ).trim();

    const root = apiBase
        .replace(/\/api\/?$/, '')
        .replace(/\/+$/, '');

    if (root.startsWith('https://')) {
        return root.replace(/^https:\/\//, 'wss://') + '/ws';
    }

    if (root.startsWith('http://')) {
        return root.replace(/^http:\/\//, 'ws://') + '/ws';
    }

    throw new Error('Invalid VITE_API_BASE_URL configuration.');
}

export function connectNotificationSocket({
                                              token,
                                              userId,
                                              onUnreadCount,
                                              onConnected,
                                              onError,
                                          }) {
    disconnectNotificationSocket();

    if (!token || !userId) {
        onError?.('Login token or user ID is missing.');
        return null;
    }

    const client = new Client({
        brokerURL: getWebSocketUrl(),

        connectHeaders: {
            Authorization: `Bearer ${token}`,
        },

        reconnectDelay: 5000,
        heartbeatIncoming: 10000,
        heartbeatOutgoing: 10000,

        onConnect: () => {
            client.subscribe(
                `/topic/notifications/${userId}`,
                (message) => {
                    try {
                        const payload = JSON.parse(message.body);

                        if (payload.type === 'UNREAD_COUNT_UPDATED') {
                            onUnreadCount?.(
                                Number(
                                    payload.unreadCount ??
                                    payload.count ??
                                    0
                                )
                            );
                        }
                    } catch (error) {
                        console.error(
                            'Invalid notification message:',
                            error
                        );
                    }
                },
                {
                    id: `notifications-${userId}`,
                }
            );

            onConnected?.();
        },

        onStompError: (frame) => {
            console.error(
                'Notification STOMP error:',
                frame.headers?.message,
                frame.body
            );

            onError?.(
                frame.headers?.message ||
                'Notification STOMP connection failed.'
            );
        },

        onWebSocketError: (error) => {
            console.error('Notification WebSocket error:', error);
            onError?.('Notification WebSocket connection failed.');
        },

        onWebSocketClose: (event) => {
            console.warn(
                'Notification WebSocket closed:',
                event.code,
                event.reason
            );
        },
    });

    notificationClient = client;
    client.activate();

    return client;
}

export function disconnectNotificationSocket() {
    if (notificationClient) {
        const client = notificationClient;
        notificationClient = null;

        client.deactivate().catch((error) => {
            console.error(
                'Notification socket disconnect failed:',
                error
            );
        });
    }
}
