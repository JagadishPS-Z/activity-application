import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import { getActivityDetail } from '../services/api';
import { Box, Button, Card, CardContent, Chip, CircularProgress, Container, Divider, Grid, Typography } from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import DirectionsRunIcon from '@mui/icons-material/DirectionsRun';
import DirectionsWalkIcon from '@mui/icons-material/DirectionsWalk';
import DirectionsBikeIcon from '@mui/icons-material/DirectionsBike';
import LocalFireDepartmentIcon from '@mui/icons-material/LocalFireDepartment';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import TipsAndUpdatesIcon from '@mui/icons-material/TipsAndUpdates';
import HealthAndSafetyIcon from '@mui/icons-material/HealthAndSafety';
import TrendingUpIcon from '@mui/icons-material/TrendingUp';

const ActivityDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [activity, setActivity] = useState(null);
  const [recommendation, setRecommendation] = useState(null);

  useEffect(() => {
    const fetchActivityDetail = async () => {
      try {
        const response = await getActivityDetail(id);
        setActivity(response.data);
        console.log(response)
        setRecommendation(response.data.recommendations);
      } catch (error) {
        console.error(error);
      }
    }

    fetchActivityDetail();
  }, [id]);

  const getActivityIcon = (type) => {
    switch(type) {
      case 'RUNNING': return <DirectionsRunIcon sx={{ fontSize: 40 }} />;
      case 'WALKING': return <DirectionsWalkIcon sx={{ fontSize: 40 }} />;
      case 'CYCLING': return <DirectionsBikeIcon sx={{ fontSize: 40 }} />;
      default: return <DirectionsRunIcon sx={{ fontSize: 40 }} />;
    }
  };

  const getActivityColor = (type) => {
    switch(type) {
      case 'RUNNING': return '#667eea';
      case 'WALKING': return '#f093fb';
      case 'CYCLING': return '#4facfe';
      default: return '#667eea';
    }
  };

  if (!activity) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '60vh' }}>
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <Button 
        startIcon={<ArrowBackIcon />} 
        onClick={() => navigate('/activities')}
        sx={{ mb: 3 }}
      >
        Back to Activities
      </Button>

      <Card sx={{ mb: 3, boxShadow: '0 2px 8px rgba(0,0,0,0.1)' }}>
        <CardContent>
          <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
            <Box 
              sx={{ 
                bgcolor: getActivityColor(activity.activityType), 
                color: 'white', 
                p: 2, 
                borderRadius: 2,
                display: 'flex',
                mr: 3
              }}
            >
              {getActivityIcon(activity.activityType)}
            </Box>
            <Box>
              <Typography variant="h4" sx={{ fontWeight: 600 }}>
                {activity.activityType.charAt(0) + activity.activityType.slice(1).toLowerCase()}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                {new Date(activity.createdAt).toLocaleString()}
              </Typography>
            </Box>
          </Box>

          <Grid container spacing={2}>
            <Grid item xs={12} sm={6}>
              <Box sx={{ display: 'flex', alignItems: 'center', p: 2, bgcolor: '#f5f7fa', borderRadius: 2 }}>
                <AccessTimeIcon sx={{ mr: 2, color: 'primary.main' }} />
                <Box>
                  <Typography variant="body2" color="text.secondary">Duration</Typography>
                  <Typography variant="h6" sx={{ fontWeight: 600 }}>{activity.duration} minutes</Typography>
                </Box>
              </Box>
            </Grid>
            <Grid item xs={12} sm={6}>
              <Box sx={{ display: 'flex', alignItems: 'center', p: 2, bgcolor: '#fff3e0', borderRadius: 2 }}>
                <LocalFireDepartmentIcon sx={{ mr: 2, color: '#e65100' }} />
                <Box>
                  <Typography variant="body2" color="text.secondary">Calories Burned</Typography>
                  <Typography variant="h6" sx={{ fontWeight: 600, color: '#e65100' }}>{activity.calorie} cal</Typography>
                </Box>
              </Box>
            </Grid>
          </Grid>
        </CardContent>
      </Card>

      {recommendation && (
        <Card sx={{ boxShadow: '0 2px 8px rgba(0,0,0,0.1)' }}>
          <CardContent>
            <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
              <TipsAndUpdatesIcon sx={{ mr: 1, color: 'primary.main' }} />
              <Typography variant="h5" sx={{ fontWeight: 600 }}>AI Recommendations</Typography>
            </Box>
            
            <Box sx={{ mb: 3, p: 2, bgcolor: '#f5f7fa', borderRadius: 2 }}>
              <Typography variant="body1" sx={{ lineHeight: 1.8 }}>
                {activity.recommendation}
              </Typography>
            </Box>
            
            {activity?.improvements && activity.improvements.length > 0 && (
              <>
                <Divider sx={{ my: 3 }} />
                <Box sx={{ mb: 3 }}>
                  <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                    <TrendingUpIcon sx={{ mr: 1, color: '#4caf50' }} />
                    <Typography variant="h6" sx={{ fontWeight: 600 }}>Improvements</Typography>
                  </Box>
                  {activity.improvements.map((improvement, index) => (
                    <Box key={index} sx={{ display: 'flex', mb: 1.5 }}>
                      <Typography sx={{ mr: 1 }}>•</Typography>
                      <Typography>{improvement}</Typography>
                    </Box>
                  ))}
                </Box>
              </>
            )}
            
            {activity?.suggestions && activity.suggestions.length > 0 && (
              <>
                <Divider sx={{ my: 3 }} />
                <Box sx={{ mb: 3 }}>
                  <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                    <TipsAndUpdatesIcon sx={{ mr: 1, color: '#ff9800' }} />
                    <Typography variant="h6" sx={{ fontWeight: 600 }}>Suggestions</Typography>
                  </Box>
                  {activity.suggestions.map((suggestion, index) => (
                    <Box key={index} sx={{ display: 'flex', mb: 1.5 }}>
                      <Typography sx={{ mr: 1 }}>•</Typography>
                      <Typography>{suggestion}</Typography>
                    </Box>
                  ))}
                </Box>
              </>
            )}
            
            {activity?.safety && activity.safety.length > 0 && (
              <>
                <Divider sx={{ my: 3 }} />
                <Box>
                  <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                    <HealthAndSafetyIcon sx={{ mr: 1, color: '#f44336' }} />
                    <Typography variant="h6" sx={{ fontWeight: 600 }}>Safety Guidelines</Typography>
                  </Box>
                  {activity.safety.map((safety, index) => (
                    <Box key={index} sx={{ display: 'flex', mb: 1.5 }}>
                      <Typography sx={{ mr: 1 }}>•</Typography>
                      <Typography>{safety}</Typography>
                    </Box>
                  ))}
                </Box>
              </>
            )}
          </CardContent>
        </Card>
      )}
    </Container>
  )
}

export default ActivityDetail