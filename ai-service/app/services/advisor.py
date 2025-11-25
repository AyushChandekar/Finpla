from groq import Groq
from app import config
import re

SYSTEM_PROMPT = "You are a knowledgeable personal finance advisor for Indian users. Provide practical, actionable financial advice about budgeting, saving, investing, and expense management. Use Indian context (₹, Nifty, mutual funds, etc.)."

_client = None

def _get_client() -> Groq:
    global _client
    if _client is None:
        if not config.GROQ_API_KEY:
            raise RuntimeError("GROQ_API_KEY not set")
        _client = Groq(api_key=config.GROQ_API_KEY)
    return _client

def _get_fallback_response(prompt: str) -> str:
    """Provide rule-based financial advice when AI is unavailable"""
    prompt_lower = prompt.lower()
    
    # Investment advice
    if any(word in prompt_lower for word in ['invest', 'investment', 'nifty', 'stocks', 'mutual fund', 'sip']):
        return """Here are general investment guidelines:

1. Emergency Fund First: Keep 6 months of expenses in a savings account before investing.

2. Risk Assessment: Consider your age and risk tolerance. A common rule is: Equity % = 100 - your age.

3. For Nifty Index Funds:
   • Low risk, long-term (5+ years) investment
   • Start with 10-20% of monthly income
   • Use SIP (Systematic Investment Plan) for rupee cost averaging

4. Diversify: Don't put all money in one investment
   • 60% Equity (Nifty Index/Large Cap)
   • 30% Debt (Fixed Deposits/Bonds)
   • 10% Gold/Alternative assets

5. Review quarterly and rebalance annually

Note: This is general guidance. Consider consulting a certified financial advisor for personalized advice."""
    
    # Savings advice
    if any(word in prompt_lower for word in ['save', 'saving', 'savings']):
        return """Practical money-saving tips:

1. Follow the 50-30-20 Rule:
   • 50% for needs (rent, food, utilities)
   • 30% for wants (entertainment, shopping)
   • 20% for savings and investments

2. Automate Savings:
   • Set up automatic transfer on salary day
   • Treat savings as a non-negotiable expense

3. Cut Unnecessary Expenses:
   • Review subscriptions monthly
   • Cook at home more often
   • Use public transport when possible

4. Build Emergency Fund:
   • Target: 6 months of expenses
   • Keep in easily accessible savings account

5. Track Every Expense:
   • Use apps like FinPla to monitor spending
   • Identify and eliminate money leaks"""
    
    # Budget advice
    if any(word in prompt_lower for word in ['budget', 'expense', 'spending']):
        return """Budget management tips:

1. Track All Expenses:
   • Note every transaction, even small ones
   • Use categories to identify spending patterns

2. Set Realistic Limits:
   • Analyze 3 months of spending first
   • Set category-wise budgets
   • Allow 10% buffer for unexpected costs

3. Reduce Top Expenses:
   • Identify your highest spending category
   • Set a 10-15% reduction goal
   • Find alternatives and substitutes

4. Review Weekly:
   • Check spending vs budget every week
   • Adjust behavior mid-month if needed

5. Use the Envelope Method:
   • Allocate fixed amount per category
   • Stop spending when envelope is empty"""
    
    # Debt advice
    if any(word in prompt_lower for word in ['debt', 'loan', 'emi', 'credit card']):
        return """Debt management strategies:

1. List All Debts:
   • Write down each debt amount and interest rate
   • Prioritize high-interest debts first

2. Snowball Method:
   • Pay minimum on all debts
   • Put extra money toward smallest debt
   • Once paid, move to next smallest

3. Credit Card Tips:
   • Always pay full balance, avoid minimum payment
   • High interest (18-36% annually) costs you heavily
   • Use only for planned purchases

4. EMI Management:
   • Keep total EMIs below 40% of monthly income
   • Avoid new EMIs until existing ones reduce

5. Build Credit Score:
   • Pay all bills on time
   • Keep credit utilization below 30%"""
    
    # Tax advice
    if any(word in prompt_lower for word in ['tax', '80c', 'deduction', 'income tax']):
        return """Tax saving tips (India):

1. Section 80C (₹1.5 lakh limit):
   • ELSS Mutual Funds (best returns)
   • PPF (Public Provident Fund)
   • Life Insurance premium
   • Home loan principal

2. Section 80D:
   • Health insurance premiums
   • Up to ₹25,000 (₹50,000 for senior citizens)

3. NPS (National Pension System):
   • Additional ₹50,000 under 80CCD(1B)

4. HRA and Home Loan:
   • House Rent Allowance if living in rented house
   • Home loan interest deduction

5. Keep Records:
   • Maintain all investment proofs
   • Submit to employer or file ITR"""
    
    # Default financial advice
    return """General personal finance advice:

1. Create a Budget:
   • Track income and expenses
   • Allocate money to categories
   • Review and adjust monthly

2. Build Emergency Fund:
   • Save 6 months of living expenses
   • Keep in liquid savings account

3. Start Investing Early:
   • Time in market beats timing the market
   • Start with as little as ₹500/month
   • Increase as income grows

4. Manage Debt Wisely:
   • Avoid high-interest loans
   • Pay credit card bills in full
   • Keep EMIs below 40% of income

5. Increase Income:
   • Learn new skills
   • Seek promotions or job changes
   • Consider side income sources

6. Review Quarterly:
   • Check financial goals progress
   • Rebalance investments
   • Adjust budget as needed

What specific aspect would you like more details on?"""

def chat(messages: list[dict], context: dict | None) -> str:
    # Extract user prompt
    user_prompt = ""
    for msg in messages:
        if msg.get("role") == "user":
            user_prompt = msg.get("content", "")
            break
    
    # Try to use Groq API if available
    if config.GROQ_API_KEY:
        try:
            groq_msgs = [{"role": "system", "content": SYSTEM_PROMPT}]
            if context:
                groq_msgs.append({"role": "system", "content": f"Context: {context}"})
            groq_msgs.extend(messages)
            client = _get_client()
            resp = client.chat.completions.create(
                model=config.GROQ_MODEL,
                messages=groq_msgs,
                temperature=0.7,
                max_tokens=1024,
            )
            return resp.choices[0].message.content.strip()
        except Exception as e:
            # Fall back to rule-based response
            print(f"Groq API error, using fallback: {e}")
            return _get_fallback_response(user_prompt)
    else:
        # No API key, use fallback
        return _get_fallback_response(user_prompt)
