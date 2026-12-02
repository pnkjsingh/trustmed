# Day 3 task 1
# import os
# from openai import OpenAI
# from dotenv import load_dotenv

# # Load .env variables
# load_dotenv()

# # Initialize the OpenAI client
# client = OpenAI(api_key=os.getenv("OPENAI_API_KEY"))

# print("🤖 AI Agent is ready! Type 'exit' to stop.")

# messages = [
#     {"role": "system", "content": "You are a helpful assistant for the TrustMed project."}
# ]

# while True:
#     user_input = input("You: ")
#     if user_input.lower() == "exit":
#         print("👋 Goodbye!")
#         break

#     messages.append({"role": "user", "content": user_input})

#     try:
#         response = client.chat.completions.create(
#             model="gpt-4o-mini",
#             messages=messages
#         )

#         bot_reply = response.choices[0].message.content
#         print("AI:", bot_reply)
#         messages.append({"role": "assistant", "content": bot_reply})

#     except Exception as e:
#         print("❌ Error:", e)


# Day 3 Task 2
import os
import requests
from openai import OpenAI
from dotenv import load_dotenv

# Load environment variables
load_dotenv()

# Initialize the OpenAI client
client = OpenAI(api_key=os.getenv("OPENAI_API_KEY"))

# Chat memory to maintain context
messages = [
    {"role": "system", "content": "You are a helpful assistant for the TrustMed project. You can fetch claim data from ClaimService when asked."}
]

print("🤖 AI Agent is ready! Type 'exit' to stop.")

def get_claim_data(claim_id):
    """Fetch claim data from ClaimService API"""
    try:
        url = f"http://localhost:8010/api/claims/get/{claim_id}"
        response = requests.get(url)
        if response.status_code == 200:
            return response.json()
        else:
            return {"error": f"Failed to fetch claim {claim_id}. Status code: {response.status_code}"}
    except Exception as e:
        return {"error": str(e)}

while True:
    user_input = input("You: ")

    if user_input.lower() == "exit":
        print("👋 Goodbye!")
        break

    # Check if user asked for a claim
    # if "claim" in user_input.lower() and any(x in user_input.upper() for x in ["CLM", "CLM-"]):
    #     claim_id = user_input.upper().split("CLM")[-1].strip()
    #     claim_id = "CLM" + claim_id if not claim_id.startswith("CLM") else claim_id
    #     claim_data = get_claim_data(claim_id)
    #     print("📄 Claim Data:", claim_data)
    #     continue

    # Check if user asked for a claim
    if "claim" in user_input.lower() and any(x in user_input.upper() for x in ["CLM", "CLM-"]):
        claim_id = user_input.upper().split("CLM")[-1].strip()
        claim_id = "CLM" + claim_id if not claim_id.startswith("CLM") else claim_id
        claim_response = get_claim_data(claim_id)

        # Handle success or error
        if "data" in claim_response and isinstance(claim_response["data"], dict):
            c = claim_response["data"]
            human_readable = (
                f"✅ Claim {c['claimNumber']} belongs to {c['insuredName']}. "
                f"It’s a {c['claimType']} claim filed with {c['insuranceCompany']} on {c['claimDate']}. "
                f"The claim amount is ₹{c['claimAmount']}, and the policy number is {c['policyNumber']}. "
                f"The ID provided is {c['idName']} ({c['idNumber']}). "
                f"This case is currently assigned to {c['assignedTo']}."
            )
            print("\nAI:", human_readable, "\n")
        else:
            print("❌ Error:", claim_response.get("error", "Unable to fetch claim details."))
        continue

    try:
        # Add user message to chat memory
        messages.append({"role": "user", "content": user_input})

        # Get AI response
        response = client.chat.completions.create(
            model="gpt-4o-mini",
            messages=messages
        )

        ai_reply = response.choices[0].message.content
        print("AI:", ai_reply)

        # Add AI reply to memory
        messages.append({"role": "assistant", "content": ai_reply})

    except Exception as e:
        print("❌ Error:", e)



# Day 3 task updated version
# # -----------------------------------------------------------------------------------------------------------------------
# # Below code send claim data to openAI for generate data in Human readable formate while previously we did it manually.
# # -----------------------------------------------------------------------------------------------------------------------
# import os
# import requests
# from openai import OpenAI
# from dotenv import load_dotenv

# # ------------------ Load Environment Variables ------------------
# load_dotenv()

# # Initialize OpenAI client
# client = OpenAI(api_key=os.getenv("OPENAI_API_KEY"))

# # ClaimService API Base URL
# CLAIM_API_URL = "http://localhost:8010/api/claims/get/"


# # ------------------ Function to Get Claim Data ------------------
# def get_claim_data(claim_number):
#     try:
#         url = f"{CLAIM_API_URL}{claim_number}"
#         response = requests.get(url)
#         if response.status_code == 200:
#             return response.json()
#         else:
#             return {"error": f"Failed to fetch claim details (Status: {response.status_code})"}
#     except Exception as e:
#         return {"error": str(e)}


# # ------------------ Function to Generate AI Summary ------------------
# def summarize_claim_data(claim_data):
#     """
#     Send claim details to OpenAI model and get a human-friendly summary.
#     """
#     try:
#         response = client.chat.completions.create(
#             model="gpt-4o-mini",
#             messages=[
#                 {"role": "system", "content": "You are a helpful assistant that explains claim details clearly and politely."},
#                 {"role": "user", "content": f"Explain this claim data in human language: {claim_data}"}
#             ]
#         )
#         return response.choices[0].message.content.strip()
#     except Exception as e:
#         return f"⚠️ AI Summary Error: {e}"


# # ------------------ Main Chat Loop ------------------
# def chat():
#     print("🤖 AI Agent is ready! Type 'exit' to stop.\n")

#     while True:
#         user_input = input("You: ")

#         if user_input.lower() == "exit":
#             print("👋 Goodbye!")
#             break

#         # Handle claim queries
#         if "claim" in user_input.lower() and any(x in user_input.upper() for x in ["CLM", "CLM-"]):
#             # Extract claim number (e.g., CLM78940)
#             parts = user_input.upper().split("CLM")
#             claim_number = "CLM" + parts[-1].strip() if len(parts) > 1 else None

#             if not claim_number:
#                 print("❌ Please specify a valid claim number like CLM78940.")
#                 continue

#             print(f"⏳ Fetching details for claim {claim_number}...")

#             claim_response = get_claim_data(claim_number)

#             # Handle errors
#             if "error" in claim_response:
#                 print("❌ Error:", claim_response["error"])
#                 continue

#             # Extract claim data
#             claim_data = claim_response.get("data")
#             if not claim_data:
#                 print("⚠️ No claim data found.")
#                 continue

#             # AI-generated summary
#             ai_summary = summarize_claim_data(claim_data)
#             print("\nAI:", ai_summary, "\n")

#         else:
#             # Normal chat response
#             try:
#                 response = client.chat.completions.create(
#                     model="gpt-4o-mini",
#                     messages=[
#                         {"role": "system", "content": "You are a helpful assistant for the TrustMed project."},
#                         {"role": "user", "content": user_input}
#                     ]
#                 )
#                 bot_reply = response.choices[0].message.content
#                 print("AI:", bot_reply, "\n")
#             except Exception as e:
#                 print("❌ Error:", e)


# # ------------------ Run Script ------------------
# if __name__ == "__main__":
#     chat()
