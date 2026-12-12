package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Riftmarked Knight
 * {1}{W}{W}
 * Creature — Human Rebel Knight
 * 2/2
 * Protection from black; flanking
 * Suspend 3—{1}{W}{W}
 * When the last time counter is removed from this card while it's exiled, create a 2/2 black Knight
 * creature token with flanking, protection from white, and haste.
 */
val RiftmarkedKnight = card("Riftmarked Knight") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel Knight"
    power = 2
    toughness = 2
    oracleText = "Protection from black; flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets -1/-1 until end of turn.)\n" +
        "Suspend 3—{1}{W}{W}\n" +
        "When the last time counter is removed from this card while it's exiled, create a 2/2 black Knight creature token with flanking, protection from white, and haste."

    keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))
    keywords(Keyword.FLANKING)
    keywordAbility(KeywordAbility.suspend("{1}{W}{W}", 3))

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.TIME, lastRemoved = true)
        triggerZone = Zone.EXILE
        effect = Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Knight"),
            keywords = setOf(Keyword.FLANKING, Keyword.HASTE),
            staticAbilities = listOf(GrantProtection(Color.WHITE, GroupFilter.source())),
            imageUri = "https://cards.scryfall.io/normal/front/c/3/c31ce82f-6c4a-4986-be1e-032348504ad6.jpg?1783927697",
        )
        description = "When the last time counter is removed from this card while it's exiled, create a " +
            "2/2 black Knight creature token with flanking, protection from white, and haste."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "William O'Connor"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d503b565-a3c8-4b57-9e30-fb97d2a49afa.jpg?1783943168"
        ruling("2024-02-02", "If this is suspended, then when the last time counter is removed from it, both its triggered ability and the \"you may cast this spell\" part of the suspend ability will trigger. They can be put on the stack in either order.")
    }
}
