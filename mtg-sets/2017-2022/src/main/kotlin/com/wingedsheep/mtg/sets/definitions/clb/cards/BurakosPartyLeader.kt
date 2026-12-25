package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BurakosPartyLeader = card("Burakos, Party Leader") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Orc"
    power = 2
    toughness = 4
    oracleText = "Burakos is also a Cleric, Rogue, Warrior, and Wizard.\n" +
        "Whenever Burakos attacks, defending player loses X life and you create X Treasure tokens, where X " +
        "is the number of creatures in your party.\n" +
        "Choose a Background (You can have a Background as a second commander.)"

    staticAbility {
        ability = GrantSubtype("Cleric", GroupFilter.source())
    }

    staticAbility {
        ability = GrantSubtype("Rogue", GroupFilter.source())
    }

    staticAbility {
        ability = GrantSubtype("Warrior", GroupFilter.source())
    }

    staticAbility {
        ability = GrantSubtype("Wizard", GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.LoseLife(DynamicAmounts.partySize(), EffectTarget.PlayerRef(Player.DefendingPlayer)) then Effects.CreateTreasure(DynamicAmounts.partySize())
    }

    keywordAbility(KeywordAbility.chooseABackground())

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "622"
        artist = "Caroline Gariba"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8acd5ba4-444e-4ac7-a888-6230be54374d.jpg?1783922534"
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won't usually be a creature anyway).")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
        ruling("2022-06-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
    }
}
