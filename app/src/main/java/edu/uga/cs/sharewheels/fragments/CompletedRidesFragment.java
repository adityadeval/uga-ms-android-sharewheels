package edu.uga.cs.sharewheels.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.uga.cs.sharewheels.R;
import edu.uga.cs.sharewheels.adapters.AdapterDisplayMyRidesFrag;
import edu.uga.cs.sharewheels.databinding.FragmentCompletedRidesBinding;
import edu.uga.cs.sharewheels.datamodels.Ride;
import edu.uga.cs.sharewheels.datamodels.User;
import edu.uga.cs.sharewheels.firebaseutils.FirebaseOps;
import edu.uga.cs.sharewheels.firebaseutils.GetAllRidesFromDBCallback;
import edu.uga.cs.sharewheels.firebaseutils.UserDetailsCallback;

// Shows the rides of the logged in user that both the rider and the driver have confirmed.
public class CompletedRidesFragment extends Fragment {

    private FragmentCompletedRidesBinding binding;
    private FirebaseOps m_firebaseops_instance;
    private AdapterDisplayMyRidesFrag adapter;
    private RecyclerView rv_completed_rides;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        m_firebaseops_instance = new FirebaseOps();
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCompletedRidesBinding.inflate(inflater, container, false);
        View root = binding.getRoot();
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rv_completed_rides = view.findViewById(R.id.rv_completed_rides);
        rv_completed_rides.setLayoutManager(new LinearLayoutManager(getActivity()));
        adapter = new AdapterDisplayMyRidesFrag(getActivity(), new ArrayList<>(), this);
        rv_completed_rides.setAdapter(adapter);

        m_firebaseops_instance.get_user_as_obj(getActivity(), new UserDetailsCallback() {
            @Override
            public void onUserDetailsFetched(User user) {
                showCompletedRides(user.getRidesList());
            }

            @Override
            public void onUserDetailsFailed(String errorMessage) {
                Toast.makeText(getContext(), "Failed to fetch user details: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    public void showCompletedRides(List<String> ridesList) {
        m_firebaseops_instance.fetchUserRides(ridesList, new GetAllRidesFromDBCallback() {
            @Override
            public void onRideDataReceived(ArrayList<Ride> rideList) {
                // Of all the rides of this user, this tab shows only the completed ones.
                ArrayList<Ride> completedRides = new ArrayList<>();
                for (Ride ride : rideList) {
                    if (ride.isCompleted()) {
                        completedRides.add(ride);
                    }
                }
                adapter.updateData(completedRides);
            }

            @Override
            public void onRideDataFailed(String error) {
                Toast.makeText(getContext(), "Error fetching rides: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
