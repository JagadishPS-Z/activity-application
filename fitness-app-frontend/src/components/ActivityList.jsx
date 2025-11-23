import { Box, Card, CardContent, Chip, Grid, Typography } from '@mui/material'
import DirectionsRunIcon from '@mui/icons-material/DirectionsRun';
import DirectionsWalkIcon from '@mui/icons-material/DirectionsWalk';
import DirectionsBikeIcon from '@mui/icons-material/DirectionsBike';
import LocalFireDepartmentIcon from '@mui/icons-material/LocalFireDepartment';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router';
import { getActivities } from '../services/api';

const ActivityList = () => {
  const [activities, setActivities] = useState([]);
  const navigate = useNavigate();

  const fetchActivities = async () => {
    try {
      const response = await getActivities();
      setActivities(response.data);
    } catch (error) {
      console.error(error);
    }
  };

  useEffect(() => {
    fetchActivities();
  }, []);

  const getActivityIcon = (type) => {
    switch(type) {
      case 'RUNNING': return <DirectionsRunIcon />;
      case 'WALKING': return <DirectionsWalkIcon />;
      case 'CYCLING': return <DirectionsBikeIcon />;
      default: return <DirectionsRunIcon />;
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

  if (activities.length === 0) {
    return (
      <Box sx={{ textAlign: 'center', py: 8 }}>
        <Typography variant="h6" color="text.secondary">
          No activities yet. Add your first activity above!
        </Typography>
      </Box>
    );
  }

  return (
    <Grid container spacing={3}>
      {activities.map((activity) => (
        <Grid item xs={12} sm={6} md={4} key={activity.id}>
          <Card 
            sx={{
              cursor: 'pointer',
              transition: 'all 0.3s ease',
              boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
              '&:hover': {
                transform: 'translateY(-4px)',
                boxShadow: '0 8px 16px rgba(0,0,0,0.15)',
              }
            }}
            onClick={() => navigate(`/activities/${activity.id}`)}
          >
            <CardContent>
              <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                <Box 
                  sx={{ 
                    bgcolor: getActivityColor(activity.type), 
                    color: 'white', 
                    p: 1, 
                    borderRadius: 2,
                    display: 'flex',
                    mr: 2
                  }}
                >
                  {getActivityIcon(activity.type)}
                </Box>
                <Typography variant='h6' sx={{ fontWeight: 600 }}>
                  {activity.type.charAt(0) + activity.type.slice(1).toLowerCase()}
                </Typography>
              </Box>
              
              <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap' }}>
                <Chip 
                  icon={<AccessTimeIcon />} 
                  label={`${activity.duration} min`}
                  size="small"
                  sx={{ bgcolor: '#f5f7fa' }}
                />
                <Chip 
                  icon={<LocalFireDepartmentIcon />} 
                  label={`${activity.caloriesBurned} cal`}
                  size="small"
                  sx={{ bgcolor: '#fff3e0', color: '#e65100' }}
                />
              </Box>
              
              <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mt: 2 }}>
                {new Date(activity.startTime).toLocaleString()}
              </Typography>
            </CardContent>
          </Card>
        </Grid>
      ))}
    </Grid>
  )
}

export default ActivityList