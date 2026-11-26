import {defineConfig} from 'vite';
export default defineConfig({server:{proxy:{'/api/tickets':'http://localhost:8082','/api/reports':'http://localhost:8083','/api':'http://localhost:8081'}}});
