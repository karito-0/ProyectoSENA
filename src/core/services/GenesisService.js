import { api } from '../utils/apiClient.js';
export default class GenesisService {
  documents() { return api('/genesis/documentos'); }
}
