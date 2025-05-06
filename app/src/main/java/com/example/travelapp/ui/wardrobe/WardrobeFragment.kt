package com.example.travelapp.ui.wardrobe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.travelapp.databinding.FragmentWardrobeBinding
import com.example.travelapp.ui.utils.FirebaseUtils
import com.example.travelapp.ui.utils.WardrobeAdaptor
import com.example.travelapp.ui.utils.WardrobeData
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import androidx.navigation.findNavController
import com.example.travelapp.R
import com.example.travelapp.ui.utils.Wardrobe

class WardrobeFragment : Fragment(), CreateWardrobeFragment.DialogNextBtnClickListener,
    WardrobeAdaptor.WardrobeAdaptorInteraction {

    private lateinit var auth: FirebaseAuth
    private lateinit var databaseReference: DatabaseReference
    private lateinit var navController: NavController
    private lateinit var binding: FragmentWardrobeBinding
    private var popUpFragment: CreateWardrobeFragment? = null
    private lateinit var adaptor: WardrobeAdaptor
    private lateinit var mList: MutableList<WardrobeData>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentWardrobeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        init(view)
        getDataFromFirebase()
        registerEvents()
    }

    private fun registerEvents() {
        binding.createWardrobe.setOnClickListener {
            if (popUpFragment != null)
                childFragmentManager.beginTransaction().remove(popUpFragment!!).commit()
            popUpFragment = CreateWardrobeFragment()
            popUpFragment!!.setListener(this)
            popUpFragment!!.show(childFragmentManager, "CreateWardrobeFragment")
        }
    }


    private fun init(view: View) {
        navController = view.findNavController()
        auth = FirebaseAuth.getInstance()
        databaseReference = FirebaseUtils.getWardrobeReference()

        binding.wardrobeRecyclerView.setHasFixedSize(true)
        binding.wardrobeRecyclerView.layoutManager = LinearLayoutManager(context)
        mList = mutableListOf()
        adaptor = WardrobeAdaptor(mList)
        adaptor.setListener(this)
        binding.wardrobeRecyclerView.adapter = adaptor

    }

    private fun getDataFromFirebase() {
        binding.progressBar.visibility = View.VISIBLE
        databaseReference.addValueEventListener(object: ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                mList.clear()
                for (wardrobeSnap in snapshot.children) {
                    val id   = wardrobeSnap.key ?: continue
                    val wObj = wardrobeSnap.getValue(Wardrobe::class.java)
                    val name = wObj?.name ?: ""
                    mList.add(WardrobeData(id, name))
                }
                adaptor.notifyDataSetChanged()
                binding.progressBar.visibility = View.GONE
            }
            override fun onCancelled(err: DatabaseError) {
                Toast.makeText(context, err.message, Toast.LENGTH_SHORT).show()
            }
        })
    }


    override fun onSaveWardrobe(wardrobe: String, wardrobeIn: TextInputEditText) {
        val ref = databaseReference.push()
        ref.setValue(Wardrobe(wardrobe))
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(context, "Wardrobe Saved Successfully.", Toast.LENGTH_SHORT).show()
                    wardrobeIn.text = null
                } else {
                    Toast.makeText(context, task.exception?.message, Toast.LENGTH_SHORT).show()
                }
                popUpFragment?.dismiss()
            }
    }


    override fun onDeleteWardrobeBtnClicked(wardrobeData: WardrobeData) {
        databaseReference.child(wardrobeData.wardrobeId).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                Toast.makeText(context, "Successfully Deleted Wardrobe.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, it.exception?.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onEditWardrobeBtnClicked(wardrobeData: WardrobeData) {
        if (popUpFragment != null)
            childFragmentManager.beginTransaction().remove(popUpFragment!!).commit()

        popUpFragment = CreateWardrobeFragment.newInstance(wardrobeData.wardrobeId, wardrobeData.wardrobe)
        popUpFragment!!.setListener(this)
        popUpFragment!!.show(childFragmentManager, CreateWardrobeFragment.TAG)
    }

    override fun onUpdateWardrobe(data: WardrobeData, wardrobeIn: TextInputEditText) {
        databaseReference
            .child(data.wardrobeId)
            .child("name")
            .setValue(wardrobeIn.text.toString())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(context, "Wardrobe Updated.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, task.exception?.message, Toast.LENGTH_SHORT).show()
                }
                wardrobeIn.text = null
                popUpFragment?.dismiss()
            }
    }


    override fun onWardrobeClicked(wardrobeData: WardrobeData) {
        val action = WardrobeFragmentDirections.actionWardrobeFragmentToItemFragment(wardrobeData.wardrobeId, wardrobeData.wardrobe)
        navController.navigate(action)
    }



}

