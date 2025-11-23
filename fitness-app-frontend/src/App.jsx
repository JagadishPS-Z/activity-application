import { AppBar, Box, Button, Container, Toolbar, Typography, CircularProgress, Alert, Snackbar } from "@mui/material";
import FitnessCenterIcon from '@mui/icons-material/FitnessCenter';
import LogoutIcon from '@mui/icons-material/Logout';
import SyncIcon from '@mui/icons-material/Sync';
import LoginIcon from '@mui/icons-material/Login';
import { useContext, useEffect, useState } from "react";
import { AuthContext } from "react-oauth2-code-pkce";
import { useDispatch } from "react-redux";
import { BrowserRouter as Router, Navigate, Route, Routes } from "react-router";
import { setCredentials } from "./store/authSlice";
import ActivityForm from "./components/ActivityForm";
import ActivityList from "./components/ActivityList";
import ActivityDetail from "./components/ActivityDetail";
import { syncStrava} from "./services/api";

const StravaButtons = () => {
  const [syncLoading, setSyncLoading] = useState(false);
  const [loginLoading, setLoginLoading] = useState(false);
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });
  const [userid,setUserid]=useState("")

  const handleSync = async () => {
    setSyncLoading(true);
    try {
      await syncStrava();
      setSnackbar({ open: true, message: 'Strava activities synced successfully!', severity: 'success' });
      setTimeout(() => window.location.reload(), 1500);
    } catch (error) {
      console.log(error);
      setSnackbar({ 
        open: true, 
        message: error.response?.data?.message || 'Failed to sync Strava activities', 
        severity: 'error' 
      });
    } finally {
      setSyncLoading(false);
    }
  };


  return (
    <>
      <Box sx={{ display: 'flex', gap: 2 }}>
        <Button
          variant="contained"
          startIcon={loginLoading ? <CircularProgress size={20} /> : <LoginIcon />}
          disabled={loginLoading}
          sx={{
            bgcolor: '#FC4C02',
            color: 'white',
            '&:hover': {
              bgcolor: '#E04402',
            }
          }}
        >
          <a style={{ textDecoration: "none", color: "inherit" }} href={`http://localhost:8087/api/strava/authorize?userId=${localStorage.getItem('userId')}`}>Login Strava</a>
        </Button>
        <Button
          variant="outlined"
          startIcon={syncLoading ? <CircularProgress size={20} /> : <SyncIcon />}
          onClick={handleSync}
          disabled={syncLoading}
          sx={{
            borderColor: '#FC4C02',
            color: '#FC4C02',
            '&:hover': {
              borderColor: '#FC4C02',
              bgcolor: 'rgba(252, 76, 2, 0.04)',
            }
          }}
        >
          {syncLoading ? 'Syncing...' : 'Sync Strava'}
        </Button>
      </Box>
      <Snackbar
        open={snackbar.open}
        autoHideDuration={4000}
        onClose={() => setSnackbar({ ...snackbar, open: false })}
        anchorOrigin={{ vertical: 'top', horizontal: 'center' }}
      >
        <Alert severity={snackbar.severity} onClose={() => setSnackbar({ ...snackbar, open: false })}>
          {snackbar.message}
        </Alert>
      </Snackbar>
    </>
  );
};

const ActvitiesPage = () => {
  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4 }}>
        <Typography variant="h4" sx={{ fontWeight: 600, color: 'primary.main' }}>
          My Activities
        </Typography>
        <StravaButtons />
      </Box>
      <ActivityForm onActivityAdded={() => window.location.reload()} />
      <ActivityList />
    </Container>
  );
}

function App() {
  const { token, tokenData, logIn, logOut } = useContext(AuthContext);
  const dispatch = useDispatch();
  
  useEffect(() => {
    if (token) {
      dispatch(setCredentials({token, user: tokenData}));
    }
  }, [token, tokenData, dispatch]);

  return (
    <Router>
      {!token ? (
        <Box
          sx={{
            height: "100vh",
            display: "flex",
            flexDirection: "column",
            alignItems: "center",
            justifyContent: "center",
            textAlign: "center",
            background: "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
            color: "white",
          }}
        >
          <FitnessCenterIcon sx={{ fontSize: 80, mb: 3 }} />
          <Typography variant="h3" gutterBottom sx={{ fontWeight: 700 }}>
            Fitness Tracker
          </Typography>
          <Typography variant="h6" sx={{ mb: 4, opacity: 0.9 }}>
            Track your activities and get AI-powered recommendations
          </Typography>
          <Button 
            variant="contained" 
            size="large" 
            onClick={() => logIn()}
            sx={{
              bgcolor: 'white',
              color: '#667eea',
              px: 5,
              py: 1.5,
              fontSize: '1.1rem',
              fontWeight: 600,
              '&:hover': {
                bgcolor: '#f0f0f0',
              }
            }}
          >
            LOGIN
          </Button>
        </Box>
      ) : (
        <Box sx={{ minHeight: '100vh', bgcolor: '#f5f7fa' }}>
          <AppBar position="static" elevation={0} sx={{ bgcolor: 'white', borderBottom: '1px solid #e0e0e0' }}>
            <Toolbar>
              <FitnessCenterIcon sx={{ mr: 2, color: 'primary.main' }} />
              <Typography variant="h6" sx={{ flexGrow: 1, color: 'text.primary', fontWeight: 600 }}>
                Fitness Tracker
              </Typography>
              <Button 
                color="inherit" 
                startIcon={<LogoutIcon />}
                onClick={() => {
                  dispatch({ type: 'auth/logout' });
                  logOut();
                }}
                sx={{ color: 'text.secondary' }}
              >
                Logout
              </Button>
            </Toolbar>
          </AppBar>
          
          <Routes>
            <Route path="/activities" element={<ActvitiesPage />}/>
            <Route path="/activities/:id" element={<ActivityDetail />}/>
            <Route path="/" element={token ? <Navigate to="/activities" replace/> : <div>Welcome! Please Login.</div>} />
          </Routes>
        </Box>
      )}
    </Router>
  )
}

export default App
