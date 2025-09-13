import React, { useEffect, useState } from 'react';
import axios from 'axios';

axios.defaults.withCredentials = true;
axios.defaults.xsrfCookieName = 'XSRF-TOKEN';
axios.defaults.xsrfHeaderName = 'X-XSRF-TOKEN';

function App() {
  const [user, setUser] = useState(null);
  const [file, setFile] = useState(null);

  useEffect(() => {
    // Check login
   axios.get('http://localhost:8080/api/user/info')
      .then(res => setUser(res.data))
      .catch(err => console.error("Login error", err));
  }, []);

  const handleFileChange = e => {
    setFile(e.target.files[0]);
  };

  const handleUpload = () => {
    const formData = new FormData();
    formData.append("file", file);

    axios.post('http://localhost:8080/api/resume/analyze', formData)
      .then(res => alert("Upload success: " + res.data.atsScore))
      .catch(err => alert("Upload error: " + err));
  };

  return (
    <div>
      <h1>Resume Upload</h1>
      {user ? <p>Logged in as {user.name}</p> : <p>Not logged in</p>}
      <input type="file" onChange={handleFileChange} />
      <button onClick={handleUpload}>Upload</button>
    </div>
  );
}

export default App;
