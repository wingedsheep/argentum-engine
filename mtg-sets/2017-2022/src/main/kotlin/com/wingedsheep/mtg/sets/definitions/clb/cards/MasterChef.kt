package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantReplacementEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MasterChef = card("Master Chef") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Enchantment — Background"
    oracleText = "Commander creatures you own have \"This creature enters with an additional +1/+1 counter on it\" " +
        "and \"Other creatures you control enter with an additional +1/+1 counter on them.\""

    // The commander has the ability as it enters, so it gets its own counter too.
    replacementEffect(EntersWithCounters(
        count = 1,
        appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature.commander().ownedByYou(), to = Zone.BATTLEFIELD)
    ))

    staticAbility {
        ability = GrantReplacementEffect(
            EntersWithCounters(count = 1, appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature.youControl(), to = Zone.BATTLEFIELD)),
            filter = GroupFilter(GameObjectFilter.Creature.commander().ownedByYou())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "241"
        artist = "Forrest Imel"
        flavorText = "You never thought \"rations\" was an appropriate term for the feasts you prepare for your party."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b534b1cb-0cd7-4b8c-bb25-42207fcba209.jpg?1783922709"
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders’ combined color identities.")
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won’t have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won’t usually be a creature anyway).")
        ruling("2022-06-10", "If your commander is entering the battlefield at the same time as other creatures, it will enter the battlefield with an additional +1/+1 counter, but the other creatures will not. This is because a replacement effect that is created by an object entering the battlefield can only apply to itself.")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2022-06-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
    }
}
