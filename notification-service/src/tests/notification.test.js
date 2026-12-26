jest.mock('../services/notificationService', () => ({
  send: jest.fn()
}));

const request = require('supertest');
const notificationService = require('../services/notificationService');
const app = require('../app');

describe('Notification Service', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('GET /actuator/health returns UP', async () => {
    const res = await request(app).get('/actuator/health');

    expect(res.statusCode).toBe(200);
    expect(res.body.status).toBe('UP');
    expect(res.body.service).toBe('notification-service');
  });

  test('POST /api/notifications/send validates input', async () => {
    const res = await request(app)
      .post('/api/notifications/send')
      .send({ type: 'INVALID' });

    expect(res.statusCode).toBe(400);
    expect(notificationService.send).not.toHaveBeenCalled();
  });

  test('POST /api/notifications/send sends notification', async () => {
    notificationService.send.mockResolvedValue({
      messageId: 'test-123'
    });

    const res = await request(app)
      .post('/api/notifications/send')
      .send({
        type: 'EMAIL',
        recipient: 'test@example.com',
        subject: 'Test',
        message: 'Hello'
      });

    expect(res.statusCode).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.messageId).toBe('test-123');
  });

  test('POST /api/notifications/send handles service errors', async () => {
    notificationService.send.mockRejectedValue(
      new Error('Delivery failed')
    );

    const res = await request(app)
      .post('/api/notifications/send')
      .send({
        type: 'EMAIL',
        recipient: 'test@example.com',
        subject: 'Test',
        message: 'Hello'
      });

    expect(res.statusCode).toBe(500);
    expect(res.body.error).toBe('Failed to send notification');
  });

  test('GET /api/notifications/health returns UP', async () => {
    const res = await request(app).get('/api/notifications/health');

    expect(res.statusCode).toBe(200);
    expect(res.body.status).toBe('UP');
  });
});
