import apiClient, { getFingerprint } from './apiClient';

/**
 * Issue API service — all CRUD operations for civic issues.
 */
const issueService = {
  /**
   * Create a new issue with optional image files.
   * Sends multipart/form-data with JSON + files.
   */
  async createIssue(issueData, imageFiles = []) {
    const formData = new FormData();

    // Append the issue JSON as a blob with correct content type
    const issueBlob = new Blob([JSON.stringify(issueData)], { type: 'application/json' });
    formData.append('issue', issueBlob);

    // Append image files
    imageFiles.forEach((file) => {
      formData.append('images', file);
    });

    const response = await apiClient.post('/issues', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },

  /**
   * Get all issues with optional filters.
   */
  async getIssues(filters = {}) {
    const params = {};
    if (filters.category) params.category = filters.category;
    if (filters.status) params.status = filters.status;
    const response = await apiClient.get('/issues', { params });
    return response.data;
  },

  /**
   * Get issues within a map bounding box.
   */
  async getIssuesInBounds(bounds) {
    const response = await apiClient.get('/issues/bounds', {
      params: {
        southLat: bounds.southLat,
        northLat: bounds.northLat,
        westLng: bounds.westLng,
        eastLng: bounds.eastLng,
      },
    });
    return response.data;
  },

  /**
   * Get a single issue by ID.
   */
  async getIssueById(id) {
    const response = await apiClient.get(`/issues/${id}`);
    return response.data;
  },

  /**
   * Upvote an issue. Uses browser fingerprint for deduplication.
   */
  async upvoteIssue(id) {
    const response = await apiClient.post(`/issues/${id}/upvote`, {
      fingerprint: getFingerprint(),
    });
    return response.data;
  },

  /**
   * Update issue status.
   */
  async updateStatus(id, status) {
    const response = await apiClient.patch(`/issues/${id}/status`, { status });
    return response.data;
  },

  /**
   * Get dashboard metrics.
   */
  async getDashboardMetrics() {
    const response = await apiClient.get('/dashboard/metrics');
    return response.data;
  },
};

export default issueService;
