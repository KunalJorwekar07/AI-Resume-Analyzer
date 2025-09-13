// src/components/ResumeUploader.jsx
import { useState } from 'react';
import { motion } from 'framer-motion';
import './ResumeUploader.css';

// A simple spinning loader icon
const Loader = () => (
  <motion.div
    className="loader"
    animate={{ rotate: 360 }}
    transition={{ duration: 1, repeat: Infinity, ease: "linear" }}
  />
);

export const ResumeUploader = ({ onUpload, isUploading }) => {
  const [file, setFile] = useState(null);

  const handleFileChange = (e) => {
    setFile(e.target.files[0]);
  };

  const handleSubmit = () => {
    if (file) {
      onUpload(file);
    }
  };

  return (
    <motion.div
      className="uploader-container"
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.5 }}
    >
      <h2>Upload Your Resume</h2>
      <p>Upload a PDF or DOCX file to get an instant analysis and ATS score.</p>
      
      <div className="upload-area">
        <input type="file" id="file-upload" onChange={handleFileChange} accept=".pdf,.doc,.docx" />
        <label htmlFor="file-upload" className="upload-label">
          {file ? `Selected: ${file.name}` : 'Click to select a file'}
        </label>
      </div>

      <motion.button
        className="button primary-button analyze-button"
        onClick={handleSubmit}
        disabled={!file || isUploading}
        whileHover={{ scale: 1.05 }}
        whileTap={{ scale: 0.95 }}
      >
        {isUploading ? <Loader /> : 'Analyze My Resume'}
      </motion.button>
    </motion.div>
  );
};