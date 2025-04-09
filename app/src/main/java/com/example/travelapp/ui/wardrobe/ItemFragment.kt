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
import com.example.travelapp.databinding.FragmentItemBinding
import com.example.travelapp.ui.item.CreateItemFragment
import com.example.travelapp.ui.utils.FirebaseUtils
import com.example.travelapp.ui.utils.ItemAdaptor
import com.example.travelapp.ui.utils.ItemData
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import androidx.navigation.findNavController
import com.example.travelapp.R

class ItemFragment : Fragment(), CreateItemFragment.DialogNextBtnClickListener,
    ItemAdaptor.ItemAdaptorInteraction {

    private lateinit var auth: FirebaseAuth
    private lateinit var databaseReference: DatabaseReference
    private lateinit var navController: NavController
    private lateinit var binding: FragmentItemBinding
    private var popUpFragment: CreateItemFragment? = null
    private lateinit var adaptor: ItemAdaptor
    private lateinit var mList: MutableList<ItemData>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentItemBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = ItemFragmentArgs.fromBundle(requireArguments())
        val wardrobeName = args.wardrobeName
        val wardrobeId = args.wardrobeId

        binding.textView.text = wardrobeName
        databaseReference = FirebaseUtils.getItemReference(wardrobeId)

        binding.backBtn.setOnClickListener {
            view.findNavController().navigate(R.id.wardrobeFragment)
        }


            init(view)
            getDataFromFirebase()
            registerEvents()

        }

        private fun registerEvents() {
            binding.createItem.setOnClickListener {
                if (popUpFragment != null)
                    childFragmentManager.beginTransaction().remove(popUpFragment!!).commit()
                popUpFragment = CreateItemFragment()
                popUpFragment!!.setListener(this)
                popUpFragment!!.show(childFragmentManager, "CreateItemFragment")
            }
        }


        private fun init(view: View) {
            navController = view.findNavController()
            auth = FirebaseAuth.getInstance()


            binding.itemRecyclerView.setHasFixedSize(true)
            binding.itemRecyclerView.layoutManager = LinearLayoutManager(context)
            mList = mutableListOf()
            adaptor = ItemAdaptor(mList)
            adaptor.setListener(this)
            binding.itemRecyclerView.adapter = adaptor

        }

        private fun getDataFromFirebase() {
            binding.progressBar.visibility = View.VISIBLE

            databaseReference.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    mList.clear()
                    for (taskSnapshot in snapshot.children) {
                        val itemData = taskSnapshot.key?.let {
                            ItemData(it, taskSnapshot.value.toString())
                        }

                        if (itemData != null) {
                            mList.add(itemData)
                        }
                    }
                    adaptor.notifyDataSetChanged()

                    binding.progressBar.visibility = View.GONE
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                }

            })
        }

        override fun onSaveItem(item: String, itemIn: TextInputEditText) {

            databaseReference.push().setValue(item).addOnCompleteListener {
                if (it.isSuccessful) {
                    Toast.makeText(context, "Item Saved Successfully.", Toast.LENGTH_SHORT).show()
                    itemIn.text = null
                } else {
                    Toast.makeText(context, it.exception?.message, Toast.LENGTH_SHORT).show()
                }

                popUpFragment?.dismiss()
            }
        }

        override fun onDeleteItemBtnClicked(itemData: ItemData) {
            databaseReference.child(itemData.itemId).removeValue().addOnCompleteListener {
                if (it.isSuccessful) {
                    Toast.makeText(context, "Successfully Deleted Item.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, it.exception?.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        override fun onEditItemBtnClicked(itemData: ItemData) {
            if (popUpFragment != null)
                childFragmentManager.beginTransaction().remove(popUpFragment!!).commit()

            popUpFragment = CreateItemFragment.newInstance(itemData.itemId, itemData.item)
            popUpFragment!!.setListener(this)
            popUpFragment!!.show(childFragmentManager, CreateItemFragment.TAG)
        }

        override fun onUpdateItem(itemData: ItemData, itemIn: TextInputEditText) {
            val map = HashMap<String, Any>()
            map[itemData.itemId] = itemData.item
            databaseReference.updateChildren(map).addOnCompleteListener {
                if (it.isSuccessful) {
                    Toast.makeText(context, "Successfully Updated Item.", Toast.LENGTH_SHORT).show()

                } else {
                    Toast.makeText(context, it.exception?.message, Toast.LENGTH_SHORT).show()
                }

                itemIn.text = null
                popUpFragment!!.dismiss()
            }
        }

    }