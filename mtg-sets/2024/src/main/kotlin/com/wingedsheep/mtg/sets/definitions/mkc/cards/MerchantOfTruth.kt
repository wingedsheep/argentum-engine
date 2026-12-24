package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MerchantOfTruth = card("Merchant of Truth") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel Detective"
    power = 2
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever a nontoken creature you control dies, investigate.\n" +
        "Clues you control have exalted. (Whenever a creature you control attacks alone, that creature " +
        "gets +1/+1 until end of turn for each instance of exalted among permanents you control.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().nontoken()).dies()
        effect = Effects.Investigate()
    }

    staticAbility {
        ability = GrantKeyword(Keyword.EXALTED, GroupFilter(GameObjectFilter.Permanent.withSubtype("Clue").youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Carissa Susilo"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f47e29e-54c5-4b1a-b9b9-d5e267a0203a.jpg?1783913051"
        ruling("2024-02-02", "Some abilities trigger “whenever you sacrifice a Clue”. Those abilities trigger whenever you sacrifice a Clue for any reason, not just to activate a Clue’s activated ability.")
        ruling("2024-02-02", "If you control multiple Merchants of Truth, Clues you control will have multiple instances of exalted.")
        ruling("2024-02-02", "If an effect refers to a Clue, it means any Clue artifact, not just a Clue artifact token. For example, you can sacrifice Wrench to pay for Alquist Proft, Master Sleuth’s activated ability.")
        ruling("2024-02-02", "Clue is an artifact type. Even though it appears on some cards with other permanent types, it’s never a creature type, a land type, or anything but an artifact type.")
        ruling("2024-02-02", "You can’t sacrifice a Clue to pay multiple costs. For example, you can’t sacrifice a Clue token to activate its own ability and also to activate Alquist Proft, Master Sleuth’s ability.")
        ruling("2024-02-02", "A creature attacks alone if it’s the only creature declared as an attacker during the declare attackers step (including creatures controlled by your teammates, if applicable). For example, exalted won’t trigger if you attack with multiple creatures and all but one of them are removed from combat. Similarly, creatures that enter the battlefield attacking later in combat won’t affect exalted abilities that have already triggered or resolved.")
        ruling("2024-02-02", "If Merchant of Truth dies at the same time as one or more other nontoken creatures you control, its second ability will trigger for each of those creatures.")
        ruling("2024-02-02", "Some spells and abilities that investigate may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won’t resolve. You won’t create any Clue tokens.")
    }
}
