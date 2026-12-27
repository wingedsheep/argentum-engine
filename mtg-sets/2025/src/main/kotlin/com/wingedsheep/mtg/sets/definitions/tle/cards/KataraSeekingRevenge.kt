package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val KataraSeekingRevenge = card("Katara, Seeking Revenge") {
    manaCost = "{3}{U/B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Warrior Ally"
    power = 3
    toughness = 3
    oracleText = "As an additional cost to cast this spell, you may waterbend {2}. (While paying a waterbend cost, " +
        "you can tap your artifacts and creatures to help. Each one pays for {1}.)\n" +
        "When Katara enters, draw a card, then discard a card unless her additional cost was paid.\n" +
        "Katara gets +1/+1 for each Lesson card in your graveyard."

    waterbendCost(amount = 2, optional = true)

    // Whether it was paid is read as she enters, so it still counts if she leaves before this resolves.
    triggeredAbility {
        trigger = Triggers.self.enters()
        triggerRestriction = Conditions.WaterbendWasPaid
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        triggerRestriction = Conditions.Not(Conditions.WaterbendWasPaid)
        effect = Effects.DrawCards(1) then Effects.Discard(1)
    }

    val lessons = DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Any.withSubtype("Lesson"))

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = lessons,
            toughnessBonus = lessons
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "148"
        artist = "Yoshioka"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1c3f58b-9323-44ea-93f0-64d5992c5674.jpg?1783904810"
        ruling("2025-10-02", "You can tap any untapped creature or artifact you control to pay a waterbend cost, even one you haven't controlled continuously since the beginning of your most recent turn.")
        ruling("2025-10-02", "\"Waterbend [cost]\" means \"Pay [cost]. For each generic mana in that cost, you may tap an untapped artifact or creature you control rather than pay that mana.\"")
        ruling("2025-10-02", "Even if the cost of the spell or ability that waterbend is part of increases or decreases, you still may only tap artifacts or creatures to pay for costs up to the amount of the generic mana in the waterbend cost.")
        ruling("2025-10-02", "If an artifact or creature you control has a mana ability with {T} in the cost, activating that ability while casting a spell or activating an ability with waterbend will result in the artifact or creature being tapped before you pay the spell's costs. You won't be able to tap it again for waterbend. Similarly, if you sacrifice an artifact or creature to activate a mana ability to pay a cost with waterbend, that artifact or creature won't be on the battlefield when you pay the spell's costs, so you won't be able to tap it for waterbend.")
        ruling("2025-10-02", "If a waterbend cost is part of the total cost to cast a spell or activate an ability, you may tap an untapped artifact or creature you control rather than pay one generic mana in that total cost any number of times up to a maximum of the amount of generic mana in the waterbend component of that total cost.")
    }
}
