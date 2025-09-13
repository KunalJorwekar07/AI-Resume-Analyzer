// src/components/AnalysisDisplay.jsx
import { motion } from 'framer-motion';
import './AnalysisDisplay.css';

const containerVariants = {
  hidden: { opacity: 0 },
  visible: {
    opacity: 1,
    transition: { staggerChildren: 0.1 }
  }
};

const itemVariants = {
  hidden: { y: 20, opacity: 0 },
  visible: { y: 0, opacity: 1 }
};

// Animated circular progress bar for the score
const ScoreCircle = ({ score }) => {
  const radius = 60;
  const circumference = 2 * Math.PI * radius;
  const strokeDashoffset = circumference - (score / 100) * circumference;

  return (
    <div className="score-circle-container">
      <svg className="score-svg" viewBox="0 0 140 140">
        <circle className="score-bg" cx="70" cy="70" r={radius} />
        <motion.circle
          className="score-fg"
          cx="70"
          cy="70"
          r={radius}
          strokeDasharray={circumference}
          initial={{ strokeDashoffset: circumference }}
          animate={{ strokeDashoffset }}
          transition={{ duration: 1.5, ease: "easeOut" }}
        />
      </svg>
      <div className="score-text">
        <motion.span
          initial={{ opacity: 0}}
          animate={{ opacity: 1}}
          transition={{ duration: 1, delay: 0.5}}
        >
          {score}
        </motion.span>
      </div>
    </div>
  );
};


export const AnalysisDisplay = ({ result, onReset }) => {
  return (
    <motion.div
      className="analysis-container"
      initial={{ opacity: 0, scale: 0.95 }}
      animate={{ opacity: 1, scale: 1 }}
      transition={{ duration: 0.5 }}
    >
      <div className="summary-card">
        <h3>Your ATS Score</h3>
        <ScoreCircle score={result.atsScore} />
        <p>This score reflects how well your resume matches key criteria for Applicant Tracking Systems.</p>
      </div>
      
      <motion.div
        className="details-grid"
        variants={containerVariants}
        initial="hidden"
        animate="visible"
      >
        <motion.div className="detail-card" variants={itemVariants}>
          <h4>Analysis Checklist</h4>
          <ul>
            {Object.entries(result.checklist).map(([item, checked]) => (
              <li key={item}>{item}</li>
            ))}
          </ul>
        </motion.div>

        <motion.div className="detail-card" variants={itemVariants}>
          <h4>Recommendations</h4>
          <ul>
            {result.recommendations.map((rec, index) => (
              <li key={index}>💡 {rec}</li>
            ))}
          </ul>
        </motion.div>
      </motion.div>
      
      <motion.button
        className="button primary-button"
        onClick={onReset}
        whileHover={{ scale: 1.05 }}
        whileTap={{ scale: 0.95 }}
      >
        Analyze Another Resume
      </motion.button>
    </motion.div>
  );
};