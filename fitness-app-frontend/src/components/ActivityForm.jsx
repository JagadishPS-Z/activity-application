import { Box, Button, Card, CardContent, FormControl, Grid, InputLabel, MenuItem, Select, TextField, Typography } from '@mui/material'
import AddIcon from '@mui/icons-material/Add';
import { useState } from 'react'
import { addActivity } from '../services/api'

const ActivityForm = ({ onActivityAdded }) => {
    const [activity, setActivity] = useState({
        type: "RUNNING", 
        duration: '', 
        caloriesBurned: '',
        additionalMetrics: {}
    });

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            await addActivity(activity);
            onActivityAdded();
            setActivity({ type: "RUNNING", duration: '', caloriesBurned: '', additionalMetrics: {} });
        } catch (error) {
            console.error(error);
        }
    }
    
    return (
        <Card sx={{ mb: 4, boxShadow: '0 2px 8px rgba(0,0,0,0.1)' }}>
            <CardContent>
                <Typography variant="h6" sx={{ mb: 3, fontWeight: 600 }}>
                    Add New Activity
                </Typography>
                <Box component="form" onSubmit={handleSubmit}>
                    <Grid container spacing={2}>
                        <Grid item xs={12} md={4}>
                            <FormControl fullWidth>
                                <InputLabel>Activity Type</InputLabel>
                                <Select
                                    value={activity.type}
                                    label="Activity Type"
                                    onChange={(e) => setActivity({...activity, type: e.target.value})}
                                >
                                    <MenuItem value="RUNNING">🏃 Running</MenuItem>
                                    <MenuItem value="WALKING">🚶 Walking</MenuItem>
                                    <MenuItem value="CYCLING">🚴 Cycling</MenuItem>
                                </Select>
                            </FormControl>
                        </Grid>
                        <Grid item xs={12} md={3}>
                            <TextField 
                                fullWidth
                                label="Duration (Minutes)"
                                type='number'
                                value={activity.duration}
                                onChange={(e) => setActivity({...activity, duration: e.target.value})}
                                required
                            />
                        </Grid>
                        <Grid item xs={12} md={3}>
                            <TextField 
                                fullWidth
                                label="Calories Burned"
                                type='number'
                                value={activity.caloriesBurned}
                                onChange={(e) => setActivity({...activity, caloriesBurned: e.target.value})}
                                required
                            />
                        </Grid>
                        <Grid item xs={12} md={2}>
                            <Button 
                                type='submit' 
                                variant='contained' 
                                fullWidth
                                startIcon={<AddIcon />}
                                sx={{ height: '56px' }}
                            >
                                Add
                            </Button>
                        </Grid>
                    </Grid>
                </Box>
            </CardContent>
        </Card>
    )
}

export default ActivityForm