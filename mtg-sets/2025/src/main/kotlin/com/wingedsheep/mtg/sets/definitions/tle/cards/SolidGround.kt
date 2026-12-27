package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ModifyCounterPlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SolidGround = card("Solid Ground") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, earthbend 3. (Target land you control becomes a 0/0 creature with " +
        "haste that's still a land. Put three +1/+1 counters on it. When it dies or is exiled, return it to " +
        "the battlefield tapped.)\n" +
        "If one or more +1/+1 counters would be put on a permanent you control, that many plus one +1/+1 " +
        "counters are put on it instead."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.LandYouControl)
        effect = Effects.Earthbend(3, t)
    }

    replacementEffect(ModifyCounterPlacement(
        appliesTo = EventPattern.CounterPlacementEvent(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            recipient = Recipient.PermanentYouControl
        )
    ))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Jason Kiantoro"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/bea7b199-0b4f-4ae3-8432-7511de794b76.jpg?1783904811"
        ruling("2025-10-02", "If a land was animated by earthbend and would go to any zone other than the graveyard or exile, it will not be returned to the battlefield by the delayed triggered ability created by earthbend.")
        ruling("2025-10-02", "If you control multiple copies of Solid Ground, they each increase the number of +1/+1 counters put on a permanent you control by one.")
        ruling("2025-10-02", "Earthbend doesn't give the land you control a color. As most lands are colorless, in most cases the resulting land creature will also be colorless.")
        ruling("2025-10-02", "You may target a land that is already a creature, perhaps because of a previous earthbend ability. The land will get the +1/+1 counters, gain haste, and have its base power and toughness set to 0/0.")
        ruling("2025-10-02", "If the targeted land becomes an illegal target before the spell or ability that includes earthbend resolves, earthbend does nothing. If the spell or ability didn't have other targets, it won't resolve.")
        ruling("2025-10-02", "If two or more effects attempt to modify how many counters would be put on a permanent you control, you choose the order to apply those effects, no matter who controls the sources of those effects.")
        ruling("2025-10-02", "If a permanent you control would enter with a number of +1/+1 counters on it, it enters with that many plus one instead.")
        ruling("2025-10-02", "The land will retain any other types, subtypes, or supertypes it previously had. It will also retain any mana abilities it had as a result of those subtypes. For example, a Forest that's turned into a creature this way can still be tapped for {G}.")
        ruling("2025-10-02", "\"Earthbend N\" means \"Target land you control becomes a 0/0 land creature with haste in addition to its other types. Put N +1/+1 counters on it. When it dies or is exiled, return it to the battlefield tapped under your control.\"")
    }
}
