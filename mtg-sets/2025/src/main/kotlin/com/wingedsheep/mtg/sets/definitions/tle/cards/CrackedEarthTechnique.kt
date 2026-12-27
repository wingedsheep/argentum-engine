package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CrackedEarthTechnique = card("Cracked Earth Technique") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery — Lesson"
    oracleText = "Earthbend 3, then earthbend 3. You gain 3 life. (To earthbend 3, target land you control becomes a " +
        "0/0 creature with haste that's still a land. Put three +1/+1 counters on it. When it dies or is " +
        "exiled, return it to the battlefield tapped.)"

    spell {
        val first = target(TargetFilter.LandYouControl)
        val second = target(TargetFilter.LandYouControl)
        effect = Effects.Earthbend(3, first) then
            Effects.Earthbend(3, second) then
            Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Ichiko Milk Tei"
        flavorText = "Against Toph, an army's greatest mistake is touching the ground."
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfcd77b0-0081-4146-880f-71c51e78bfad.jpg?1783904815"
        ruling("2025-10-02", "You can target the same land or two different lands with the multiple instances of earthbend from Cracked Earth Technique.")
        ruling("2025-10-02", "If the targeted land becomes an illegal target before the spell or ability that includes earthbend resolves, earthbend does nothing. If the spell or ability didn't have other targets, it won't resolve.")
        ruling("2025-10-02", "\"Earthbend N\" means \"Target land you control becomes a 0/0 land creature with haste in addition to its other types. Put N +1/+1 counters on it. When it dies or is exiled, return it to the battlefield tapped under your control.\"")
        ruling("2025-10-02", "If a land was animated by earthbend and would go to any zone other than the graveyard or exile, it will not be returned to the battlefield by the delayed triggered ability created by earthbend.")
        ruling("2025-10-02", "You may target a land that is already a creature, perhaps because of a previous earthbend ability. The land will get the +1/+1 counters, gain haste, and have its base power and toughness set to 0/0.")
        ruling("2025-10-02", "The land will retain any other types, subtypes, or supertypes it previously had. It will also retain any mana abilities it had as a result of those subtypes. For example, a Forest that's turned into a creature this way can still be tapped for {G}.")
        ruling("2025-10-02", "Earthbend doesn't give the land you control a color. As most lands are colorless, in most cases the resulting land creature will also be colorless.")
    }
}
