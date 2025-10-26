import http from 'k6/http';
import { check, sleep, group } from 'k6';
import { Trend, Rate } from 'k6/metrics';

let responseTime = new Trend('response_time');
let errorRate    = new Rate('errors');

//9000 requests while 2 min
export let options = {
    stages: [
        { duration: '30s', target: 10 },  // 1500 req by 100rps
        { duration: '1m',  target: 10 },  // 6000 req by 100rps
        { duration: '30s', target: 0 },   // 1500 req by 100rps
    ],
    thresholds: {
        'errors': ['rate<0.01'],
        'response_time': ['p(95)<500'],
    },
};

function randomString(length) {
    const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'
        + 'abcdefghijklmnopqrstuvwxyz'
        + '0123456789';
    let s = '';
    for (let i = 0; i < length; i++) {
        s += chars.charAt(Math.floor(Math.random() * chars.length));
    }
    return s;
}

const BASE_URL = 'http://localhost:8081/api/v1/inquiry'
const STATUS  = 'IN_PROGRESS'
const MANAGER_REF_ID = 'e7b3c5f4-8c2d-4a3b-bf5e-0c6a9d8e1f2a'
const PRODUCT_REF_ID = 'b3f5e6b7-9c8d-4e3f-bb2a-1d0e3f4a5b7e'
const CUSTOMER_REF_ID = '1'
const SOURCE = 'TG'

const params = {
    headers: {
        'Content-Type': 'application/json',
        Accept:         '*/*',
    },
};

let inquiry_guid;

export default function () {

    group('Create inquiry', () => {
        const payload = JSON.stringify({
            productRefId: PRODUCT_REF_ID,
            managerRefId: MANAGER_REF_ID,
            customerRefId: CUSTOMER_REF_ID,
            comment:      randomString(500),
            source: SOURCE
        });

        let createRes = http.post(`${BASE_URL}`, payload, params);
        responseTime.add(createRes.timings.duration);
        errorRate.add(createRes.status >= 400);
        check(createRes, {
            'create inquiry status 201': (r) => r.status === 201,
            'status set':        (r) => r.json('status') === 'NEW',
        });
        inquiry_guid = createRes.json('guid');
    });

    group('List inquiries', () => {
        let res = http.get(`${BASE_URL}?pages=0&elementsPerPage=10`);
        responseTime.add(res.timings.duration);
        errorRate.add(res.status >= 400);
        check(res, {
            'get all inquiries status 200': (r) => r.status === 200,
        });
    });

    sleep(0.15);

    group('Get inquiry by id', () => {
        let res = http.get(`${BASE_URL}/${inquiry_guid}`);
        responseTime.add(res.timings.duration);
        errorRate.add(res.status >= 400);
        check(res, {
            'get inquiry by id status 200': (r) => r.status === 200,
            'guid matches':      (r) => r.json('guid') === inquiry_guid,
        });
    });

    sleep(0.15);

    group('Update inquiry', () => {
        const payload = JSON.stringify({
            status: STATUS,
            managerRefId: MANAGER_REF_ID,
            comment:      randomString(500),
        });
        let res = http.put(`${BASE_URL}/${inquiry_guid}`, payload, params);
        responseTime.add(res.timings.duration);
        errorRate.add(res.status >= 400);
        check(res, {
            'update inquiry status 200': (r) => r.status === 200,
            'status set':        (r) => r.json('status') === STATUS,
        });
    });

    sleep (0.15)

    group('Delete inquiry', () => {
        let deleteRes = http.del(`${BASE_URL}/${inquiry_guid}`, null, params);
        responseTime.add(deleteRes.timings.duration);
        errorRate.add(deleteRes.status >= 400);
        check(deleteRes, {
            'delete inquiry status 200': (r) => r.status === 200,
        });
    });

    sleep(0.15)
}
