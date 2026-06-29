import { useState, useRef } from 'react';
import { useApp, CATEGORIES } from '../../context/AppContext';
import issueService from '../../services/issueService';
import { X, Upload, Image, MapPin, Send, Loader2, Sparkles, Trash2 } from 'lucide-react';
import './ReportForm.css';

export default function ReportForm() {
  const {
    isReportFormOpen,
    closeReportForm,
    reportLocation,
    addNotification,
    setIssues,
    issues,
  } = useApp();

  const fileInputRef = useRef(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [aiResult, setAiResult] = useState(null);
  const [imageFiles, setImageFiles] = useState([]);
  const [imagePreviews, setImagePreviews] = useState([]);
  const [dragActive, setDragActive] = useState(false);

  const [formData, setFormData] = useState({
    title: '',
    description: '',
    category: 'POTHOLE',
    severity: 3,
    latitude: '',
    longitude: '',
    address: '',
  });

  // Sync location from map click
  useState(() => {
    if (reportLocation) {
      setFormData((prev) => ({
        ...prev,
        latitude: reportLocation.lat.toFixed(6),
        longitude: reportLocation.lng.toFixed(6),
      }));
    }
  }, [reportLocation]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  // ─── Image Handling ─────────────────────────────────────────
  const handleFiles = (files) => {
    const validFiles = Array.from(files).filter(
      (f) => f.type.startsWith('image/') && f.size <= 10 * 1024 * 1024
    );

    if (imageFiles.length + validFiles.length > 3) {
      addNotification('Maximum 3 images allowed', 'warning');
      return;
    }

    const newPreviews = validFiles.map((file) => URL.createObjectURL(file));
    setImageFiles((prev) => [...prev, ...validFiles]);
    setImagePreviews((prev) => [...prev, ...newPreviews]);
  };

  const handleDrop = (e) => {
    e.preventDefault();
    setDragActive(false);
    handleFiles(e.dataTransfer.files);
  };

  const handleDrag = (e) => {
    e.preventDefault();
    setDragActive(e.type === 'dragenter' || e.type === 'dragover');
  };

  const removeImage = (index) => {
    URL.revokeObjectURL(imagePreviews[index]);
    setImageFiles((prev) => prev.filter((_, i) => i !== index));
    setImagePreviews((prev) => prev.filter((_, i) => i !== index));
  };

  // ─── Submit ─────────────────────────────────────────────────
  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    setAiResult(null);

    try {
      const issueData = {
        ...formData,
        latitude: parseFloat(formData.latitude),
        longitude: parseFloat(formData.longitude),
        severity: parseInt(formData.severity),
      };

      const response = await issueService.createIssue(issueData, imageFiles);

      // Show AI analysis
      if (response.aiSummary) {
        setAiResult({
          summary: response.aiSummary,
          priority: response.aiPriority,
          category: response.aiCategory,
          department: response.aiDepartment,
        });
      }

      // Add to local issues list
      setIssues([response, ...issues]);
      addNotification('Issue reported successfully! 🎉', 'success');

      // Reset form after brief delay (to show AI result)
      setTimeout(() => {
        resetForm();
        closeReportForm();
      }, response.aiSummary ? 3000 : 1000);

    } catch (error) {
      console.error('Failed to submit issue:', error);
      addNotification('Failed to submit issue. Please try again.', 'error');
    } finally {
      setIsSubmitting(false);
    }
  };

  const resetForm = () => {
    setFormData({
      title: '', description: '', category: 'POTHOLE',
      severity: 3, latitude: '', longitude: '', address: '',
    });
    imagePreviews.forEach((url) => URL.revokeObjectURL(url));
    setImageFiles([]);
    setImagePreviews([]);
    setAiResult(null);
  };

  if (!isReportFormOpen) return null;

  return (
    <div className="report-overlay" onClick={closeReportForm}>
      <div
        className="report-panel glass-card-static animate-slide-right"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div className="report-header">
          <div>
            <h2>Report an Issue</h2>
            <p>Help improve your community</p>
          </div>
          <button className="btn btn-ghost btn-sm" onClick={closeReportForm} id="close-report-form">
            <X size={18} />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="report-form">
          {/* Title */}
          <div className="form-group">
            <label className="form-label" htmlFor="issue-title">Title</label>
            <input
              id="issue-title"
              name="title"
              className="form-input"
              placeholder="e.g., Large pothole on Main Street"
              value={formData.title}
              onChange={handleChange}
              required
            />
          </div>

          {/* Description */}
          <div className="form-group">
            <label className="form-label" htmlFor="issue-desc">Description</label>
            <textarea
              id="issue-desc"
              name="description"
              className="form-textarea"
              placeholder="Describe the issue in detail — location landmarks, size, danger level..."
              value={formData.description}
              onChange={handleChange}
              required
              rows={4}
            />
          </div>

          {/* Category + Severity */}
          <div className="report-row">
            <div className="form-group" style={{ flex: 2 }}>
              <label className="form-label" htmlFor="issue-category">Category</label>
              <select
                id="issue-category"
                name="category"
                className="form-select"
                value={formData.category}
                onChange={handleChange}
              >
                {CATEGORIES.map((cat) => (
                  <option key={cat.value} value={cat.value}>
                    {cat.icon} {cat.label}
                  </option>
                ))}
              </select>
            </div>
            <div className="form-group" style={{ flex: 1 }}>
              <label className="form-label" htmlFor="issue-severity">Severity</label>
              <div className="severity-picker">
                {[1, 2, 3, 4, 5].map((level) => (
                  <button
                    key={level}
                    type="button"
                    className={`severity-btn ${parseInt(formData.severity) >= level ? 'severity-btn--active' : ''}`}
                    onClick={() => setFormData((prev) => ({ ...prev, severity: level }))}
                  >
                    {level}
                  </button>
                ))}
              </div>
            </div>
          </div>

          {/* Location */}
          <div className="form-group">
            <label className="form-label">
              <MapPin size={14} style={{ display: 'inline', verticalAlign: 'middle' }} /> Location
            </label>
            <div className="report-row">
              <input
                name="latitude"
                className="form-input"
                placeholder="Latitude"
                value={formData.latitude}
                onChange={handleChange}
                required
                type="number"
                step="any"
              />
              <input
                name="longitude"
                className="form-input"
                placeholder="Longitude"
                value={formData.longitude}
                onChange={handleChange}
                required
                type="number"
                step="any"
              />
            </div>
            <input
              name="address"
              className="form-input"
              placeholder="Address (optional)"
              value={formData.address}
              onChange={handleChange}
              style={{ marginTop: 'var(--space-2)' }}
            />
          </div>

          {/* Image Upload */}
          <div className="form-group">
            <label className="form-label">
              <Image size={14} style={{ display: 'inline', verticalAlign: 'middle' }} /> Photos (up to 3)
            </label>
            <div
              className={`upload-zone ${dragActive ? 'upload-zone--active' : ''}`}
              onDragEnter={handleDrag}
              onDragLeave={handleDrag}
              onDragOver={handleDrag}
              onDrop={handleDrop}
              onClick={() => fileInputRef.current?.click()}
              id="image-upload-zone"
            >
              <Upload size={24} className="upload-zone-icon" />
              <p>Drag & drop images or <strong>click to browse</strong></p>
              <span>JPEG, PNG up to 10MB each</span>
            </div>
            <input
              ref={fileInputRef}
              type="file"
              accept="image/*"
              multiple
              onChange={(e) => handleFiles(e.target.files)}
              style={{ display: 'none' }}
            />

            {/* Previews */}
            {imagePreviews.length > 0 && (
              <div className="upload-previews">
                {imagePreviews.map((preview, idx) => (
                  <div key={idx} className="upload-preview-item">
                    <img src={preview} alt={`Preview ${idx + 1}`} />
                    <button
                      type="button"
                      className="upload-preview-remove"
                      onClick={() => removeImage(idx)}
                    >
                      <Trash2 size={14} />
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>

          {/* AI Analysis Result */}
          {aiResult && (
            <div className="ai-result animate-scale-in">
              <div className="ai-result-header">
                <Sparkles size={16} />
                <span>Gemini AI Analysis</span>
              </div>
              <p>{aiResult.summary}</p>
              <div className="ai-result-meta">
                <span className="badge badge-primary">Priority: {aiResult.priority}/10</span>
                <span className="badge badge-accent">{aiResult.department}</span>
              </div>
            </div>
          )}

          {/* Submit */}
          <button
            type="submit"
            className="btn btn-primary btn-lg report-submit-btn"
            disabled={isSubmitting}
            id="submit-issue-btn"
          >
            {isSubmitting ? (
              <>
                <Loader2 size={18} className="spin" />
                Analyzing with Gemini AI...
              </>
            ) : (
              <>
                <Send size={18} />
                Submit Report
              </>
            )}
          </button>
        </form>
      </div>
    </div>
  );
}
