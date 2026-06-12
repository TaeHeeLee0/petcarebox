package com.ssafy.petcarebox.fragment

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.petcarebox.ApplicationClass
import com.ssafy.petcarebox.R
import com.ssafy.petcarebox.adapter.MyPetAdapter
import com.ssafy.petcarebox.databinding.FragmentMyPetBinding
import com.ssafy.petcarebox.databinding.LayoutPetInputBinding
import com.ssafy.petcarebox.dto.Pet
import com.ssafy.petcarebox.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyPetFragment : Fragment(R.layout.fragment_my_pet) {

    private var _binding: FragmentMyPetBinding? = null
    private val binding get() = _binding!!

    // ✅ include(layout_pet_input.xml) 전용 바인딩
    private lateinit var petInput: LayoutPetInputBinding

    private val petList = mutableListOf<Pet>()
    private lateinit var petAdapter: MyPetAdapter

    private val dogBreeds = listOf("포메라니안", "푸들", "말티즈", "시바", "진돗개", "믹스")
    private val catBreeds = listOf("코리안 숏헤어", "러시안블루", "먼치킨", "페르시안", "믹스")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentMyPetBinding.bind(view)

        // ✅ include로 들어간 View를 바인딩
        petInput = binding.includePetInput

        initRecycler()
        initSpinner()
        initListener()

        loadPets() // 처음 진입 시 목록 로딩
    }

    override fun onResume() {
        super.onResume()
        loadPets() // 돌아올 때도 갱신
    }

    private fun initRecycler() {
        petAdapter = MyPetAdapter(petList, object : MyPetAdapter.ItemClickListener {
            // 1. 수정 버튼 클릭 시
            override fun onEditClick(pet: Pet) {
                showEditDialog(pet)
            }

            // 2. 삭제 버튼 클릭 시
            override fun onDeleteClick(petId: Int) {
                deletePet(petId)
            }
        })

        binding.rvPets.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = petAdapter
        }
    }

    // 🗑️ 삭제 기능 구현
    private fun deletePet(petId: Int) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("삭제 확인")
            .setMessage("정말 삭제하시겠습니까?")
            .setPositiveButton("삭제") { _, _ ->
                RetrofitClient.api.deletePet(petId).enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (response.isSuccessful) {
                            Toast.makeText(context, "삭제되었습니다.", Toast.LENGTH_SHORT).show()
                            loadPets() // 목록 새로고침
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(context, "삭제 실패", Toast.LENGTH_SHORT).show()
                    }
                })
            }
            .setNegativeButton("취소", null)
            .show()
    }

    // ✏️ 수정 기능 구현 (특이사항 포함)
    private fun showEditDialog(pet: Pet) {
        val dialogBinding = LayoutPetInputBinding.inflate(layoutInflater)

        // 1. 기존 데이터 채워넣기
        dialogBinding.etPetName.setText(pet.name)
        dialogBinding.etAge.setText(pet.age.toString())
        dialogBinding.etWeight.setText(pet.weight.toString())
        dialogBinding.etHealthIssue.setText(pet.healthIssue)

        // ✅ [수정 포인트] 다이얼로그에서는 '등록하기' 버튼 숨기기
        dialogBinding.btnAddPet.visibility = View.GONE

        // 2. 타입 선택 (기존 로직 유지)
        if (pet.type == "CAT") dialogBinding.rgPetType.check(R.id.rbCat)
        else dialogBinding.rgPetType.check(R.id.rbDog)

        // 3. 스피너 설정 (기존 로직 유지)
        val breeds = if (pet.type == "DOG") dogBreeds else catBreeds
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, breeds)
        dialogBinding.spBreed.adapter = adapter
        val breedIndex = breeds.indexOf(pet.breed).takeIf { it >= 0 } ?: 0
        dialogBinding.spBreed.setSelection(breedIndex)

        // 4. 다이얼로그 띄우기
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("반려동물 정보 수정")
            .setView(dialogBinding.root)
            .setPositiveButton("수정") { _, _ ->
                // ... (기존 수정 로직 유지) ...
                val newName = dialogBinding.etPetName.text.toString()
                val newAge = dialogBinding.etAge.text.toString().toIntOrNull() ?: pet.age
                val newWeight = dialogBinding.etWeight.text.toString().toDoubleOrNull() ?: pet.weight
                val newType = if (dialogBinding.rgPetType.checkedRadioButtonId == R.id.rbDog) "DOG" else "CAT"
                val newBreed = dialogBinding.spBreed.selectedItem?.toString() ?: pet.breed
                val newHealthIssue = dialogBinding.etHealthIssue.text.toString().trim()

                val updatedPet = pet.copy(
                    name = newName,
                    age = newAge,
                    weight = newWeight,
                    type = newType,
                    breed = newBreed,
                    healthIssue = newHealthIssue
                )

                RetrofitClient.api.updatePet(updatedPet).enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (response.isSuccessful) {
                            Toast.makeText(context, "수정 완료!", Toast.LENGTH_SHORT).show()
                            loadPets()
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Toast.makeText(context, "수정 실패", Toast.LENGTH_SHORT).show()
                    }
                })
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun initSpinner() {
        setBreedSpinner(dogBreeds)

        petInput.rgPetType.setOnCheckedChangeListener { _: RadioGroup, checkedId: Int ->
            if (checkedId == R.id.rbDog) setBreedSpinner(dogBreeds)
            else setBreedSpinner(catBreeds)
        }
    }

    private fun setBreedSpinner(list: List<String>) {
        val ad = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, list)
        petInput.spBreed.adapter = ad
    }

    private fun initListener() {
        petInput.btnAddPet.setOnClickListener {
            addPet()
        }
    }

    // ➕ 추가 기능 구현 (특이사항 포함)
    private fun addPet() {
        val ownerId = ApplicationClass.sharedPreferencesUtil.getUser().id

        val name = petInput.etPetName.text.toString().trim()
        val ageStr = petInput.etAge.text.toString().trim()
        val weightStr = petInput.etWeight.text.toString().trim()
        // ✅ [추가] 입력된 특이사항 가져오기
        val healthIssue = petInput.etHealthIssue.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "이름을 입력하세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val age = ageStr.toIntOrNull() ?: 1
        val weight = weightStr.toDoubleOrNull() ?: 0.0

        val type = if (petInput.rgPetType.checkedRadioButtonId == R.id.rbDog) "DOG" else "CAT"
        val breed = petInput.spBreed.selectedItem?.toString() ?: "믹스"

        val pet = Pet(
            ownerId = ownerId,
            name = name,
            type = type,
            breed = breed,
            age = age,
            weight = weight,
            healthIssue = healthIssue // ✅ 반영
        )

        RetrofitClient.api.addPet(pet).enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "추가 완료!", Toast.LENGTH_SHORT).show()
                    clearInput()
                    loadPets()
                } else {
                    Toast.makeText(requireContext(), "추가 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun clearInput() {
        petInput.etPetName.setText("")
        petInput.etAge.setText("")
        petInput.etWeight.setText("")
        // ✅ [추가] 특이사항 초기화
        petInput.etHealthIssue.setText("")

        petInput.rgPetType.check(R.id.rbDog)
        setBreedSpinner(dogBreeds)
    }

    private fun loadPets() {
        val ownerId = ApplicationClass.sharedPreferencesUtil.getUser().id

        RetrofitClient.api.getPets(ownerId).enqueue(object : Callback<List<Pet>> {
            override fun onResponse(call: Call<List<Pet>>, response: Response<List<Pet>>) {
                if (response.isSuccessful) {
                    val list = response.body() ?: emptyList()
                    petAdapter.submitList(list)
                } else {
                    Toast.makeText(requireContext(), "조회 실패: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Pet>>, t: Throwable) {
                Toast.makeText(requireContext(), "서버 통신 실패", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}