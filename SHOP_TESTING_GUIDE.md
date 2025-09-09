# Shop System Testing Guide

The shop system has been significantly improved! Here's what's new and how to test it:

## 🆕 **What's Fixed/Added**

### ✅ **Smart Wall Sign System**
- **Click sides**: Places wall sign on that face, facing outward
- **Click top/bottom**: Places wall sign on front face (fallback)
- Signs face away from chest (readable from outside)
- Shows: `[SHOP]`, owner name, item name, price
- Supports all wood types (matches the sign you're holding)
- **No floating items** - keeps it clean and simple

### ✅ **Proper Chest Access**
- **Shop Owners**: Sneak + right-click to access chest inventory
- **Customers**: Left-click to buy items
- **Everyone**: Right-click for shop information

### ✅ **Better Interaction Feedback**
- Detailed shop information when browsing
- Clear purchase confirmations
- Stock level updates in real-time

### ✅ **Easy Shop Removal**
- **Shift + break the sign** = removes the shop
- **Shift + break the chest** = removes the shop
- Only works for shop owners (and admins)
- Automatic cleanup of signs

### ✅ **Coin Collection in Chest**
- When customers buy items, coins go directly into the chest
- Shop owners can access chest to collect earned coins
- No separate coin balance system - everything in the chest
- Coins stack with existing coins in chest inventory

### ✅ **Tiered Shop License System**
- **Basic License** (Tier 1): Up to 3 shops - 5 emeralds + 2 books
- **Advanced License** (Tier 2): Up to 5 shops - 10 emeralds + Basic License
- **Professional License** (Tier 3): Up to 10 shops - 15 emeralds + 1 Ancient Coin
- **Master License** (Tier 4): Up to 15 shops - 25 emeralds + 5 Ancient Coins
- All licenses obtained by trading with Librarians at different levels
- Must have license in inventory to create shops

## 🧪 **How to Test**

### **1. Creating a Shop**
```
1. Place a chest
2. Put items in it (e.g., diamonds, iron, food)
3. Hold any wooden sign (oak, birch, spruce, etc.)
4. Sneak + right-click the chest face where you want the sign
5. ✅ You should see:
   - "Shop created successfully!" message
   - Wall sign appears on the clicked face, facing outward
   - Sign is readable from the outside (not facing the chest)
   - Clean, simple appearance - no floating items
   - The sign consumed from your inventory
   - Sign shows: [SHOP], owner, item, price
```

### **2. Using Your Shop (As Owner)**
```
1. Right-click the shop chest (without sneaking)
   ✅ Shows shop status and management tips
   
2. Sneak + right-click the chest
   ✅ Opens chest inventory for restocking
   
3. Try /shop list
   ✅ Lists all your shops with clickable coordinates
   
4. Check for coins in chest after sales
   ✅ Sneak + right-click chest to see earned coins
   ✅ Coins should stack with existing coins
```

### **5. License System Testing**
```
1. Try creating shop without license
   ✅ Should get "You need a Shop License!" message
   
2. Get Basic Shop License from creative tab (or trade with Librarian)
   ✅ Can now create up to 3 shops
   
3. Try creating 4th shop with Basic License
   ✅ Should get "Shop limit reached! 3/3 shops" message
   
4. Upgrade to Advanced License
   ✅ Can now create up to 5 shops total
```

### **3. Customer Experience**
```
1. Create a second player or have a friend test
2. Give them Ancient Coins (/give @p lazyconomy:ancient_coin 64)
3. Left-click the shop chest
   ✅ Shows shop details and attempts purchase
   ✅ Deducts coins and gives items
   ✅ Updates floating display
```

### **4. Shop Removal Testing**
```
1. Create a shop as above
2. Hold shift and break the sign
   ✅ Should remove shop and floating item
   ✅ Should say "Shop #X removed!"
   
3. Or hold shift and break the chest
   ✅ Should also remove the entire shop
   ✅ Only works if you own the shop
```

### **5. Command Testing**
```
/shop - Main help menu
/shop create - Creation instructions  
/shop list - Your shops with teleport links
/shop info <id> - Detailed shop information
/shop remove <id> - Delete a shop (removes sign & display)
/shop admin list - (OP only) All shops on server
```

## 🔧 **Key Improvements Made**

1. **Face-Specific Sign Placement**: Click any chest face to place sign there
2. **Easy Creation**: Sneak + right-click any chest face with any wooden sign
3. **Access Control**: Sneaking toggles between shop interaction and inventory access
4. **Easy Removal**: Shift-break signs or chests to remove shops instantly
5. **Better Feedback**: Comprehensive information for both owners and customers
6. **Persistence**: Signs reload when server restarts
7. **Multi-wood Support**: Any wooden sign type works and matches your choice
8. **Clean Design**: No floating items or visual clutter
9. **Automatic Coin Collection**: Earned coins go directly into chest inventory
10. **Tiered License System**: Progressive shop limits through Librarian trades
11. **Shop Limit Enforcement**: Prevents unlimited shop creation

## 🐛 **Things to Watch For**

- **License Requirement**: Must have Shop License in inventory to create shops
- **Shop Limits**: Higher tier licenses allow more shops (3→5→10→15)
- **Sign Placement**: If space is blocked, shop still works but no sign appears
- **Permissions**: Only shop owners can access chest inventory (with sneaking)
- **Shop Removal**: Only owners can shift-break to remove shops
- **Commands**: All commands should work for players, admin commands need OP
- **Clean Design**: No floating items or visual clutter - just simple signs

## 🎮 **Quick Test Scenario**

1. **Get Basic Shop License** from creative tab
2. Place chest with diamonds
3. Hold oak sign, sneak + right-click **front** face of chest
4. Verify wall sign appears on front face, facing forward (outward)
5. Try different faces - signs should face outward from each
6. Right-click chest (should show shop info)
7. Sneak+right-click chest (should open chest inventory)
8. **Test license limits** - create 3 shops, try 4th (should fail)
9. Try shift+breaking the sign (should remove shop)
10. Recreate shop, switch to different player
11. Give them coins (/give @p lazyconomy:ancient_coin 64)
12. Left-click shop chest (should buy diamond)
13. **Check chest inventory** - should now contain earned coins!
14. Test with different license tiers and shop limits

The system should now feel much more complete and user-friendly!
