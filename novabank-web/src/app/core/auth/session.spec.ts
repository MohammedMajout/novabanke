import { readSession } from './session';

function token(payload: object): string {
  const body = btoa(JSON.stringify(payload)).replace(/\+/g, '-').replace(/\//g, '_');
  return `aaa.${body}.ccc`;
}

describe('readSession', () => {
  it('reads roles and customer id from the access token', () => {
    const session = readSession(token({ sub: 'sara', uid: 4, cid: 9, roles: ['CLIENT'], exp: 100 }));
    expect(session).toEqual({
      username: 'sara',
      userId: 4,
      roles: ['CLIENT'],
      customerId: 9,
      expiresAt: 100000,
    });
  });

  it('leaves the customer id empty until the profile exists', () => {
    const session = readSession(token({ sub: 'sara', uid: 4, roles: 'CLIENT', exp: 1 }));
    expect(session?.customerId).toBeNull();
    expect(session?.roles).toEqual(['CLIENT']);
  });
});
