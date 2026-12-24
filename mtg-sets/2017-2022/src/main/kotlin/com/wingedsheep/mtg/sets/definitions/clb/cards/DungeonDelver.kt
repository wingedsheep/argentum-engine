package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalDungeonRoomTriggers
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DungeonDelver = card("Dungeon Delver") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Enchantment — Background"
    oracleText = "Commander creatures you own have \"Room abilities of dungeons you own trigger an additional time.\""

    staticAbility {
        ability = GrantStaticAbility(AdditionalDungeonRoomTriggers, GroupFilter(GameObjectFilter.Creature.commander().ownedByYou()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "67"
        artist = "Edgar Sánchez Hidalgo"
        flavorText = "You're driven not by a lust for gold or baubles, but by the thrill of danger and the excitement of the unknown."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cba131bb-b8b3-4577-9f41-4700d9985134.jpg?1783922789"
        ruling("2022-06-10", "The ability Dungeon Delver grants causes the same room you ventured into to trigger an additional time. It does not cause you to move to the next room.")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders’ combined color identities.")
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
        ruling("2022-06-10", "If you control more than one permanent with this ability, or a permanent with multiple instances of this ability, the room triggers that many additional times. For example, if you control Hama Pashar, Ruin Seeker; Dungeon Delver; and a commander creature you own, room abilities of dungeons you own trigger two additional times.")
        ruling("2022-06-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won’t have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won’t usually be a creature anyway).")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
    }
}
