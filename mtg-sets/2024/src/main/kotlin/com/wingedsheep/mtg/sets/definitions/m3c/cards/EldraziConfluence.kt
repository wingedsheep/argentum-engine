package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EldraziConfluence = card("Eldrazi Confluence") {
    manaCost = "{2}{C}{C}"
    colorIdentity = ""
    typeLine = "Instant"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Target creature gets +3/-3 until end of turn.\n" +
        "• Exile target nonland permanent, then return it to the battlefield tapped under its owner's " +
        "control.\n" +
        "• Create a 1/1 colorless Eldrazi Scion creature token with \"Sacrifice this token: Add {C}.\""

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Target creature gets +3/-3 until end of turn") {
                val t = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(3, -3, t)
            }
            mode("Exile target nonland permanent, then return it tapped under its owner’s control") {
                val t = target(TargetFilter.NonlandPermanent)
                effect = Effects.Exile(t) then Effects.Move(t, Zone.BATTLEFIELD, ZonePlacement.Tapped, fromZone = Zone.EXILE)
            }
            mode("Create a 1/1 Eldrazi Scion token") {
                effect = Effects.CreateToken(
                    power = 1, toughness = 1, count = 1,
                    creatureTypes = setOf("Eldrazi", "Scion"),
                    activatedAbilities = listOf(
                        ActivatedAbility(
                            cost = Costs.SacrificeSelf,
                            effect = Effects.AddColorlessMana(1),
                            isManaAbility = true,
                            timing = TimingRule.ManaAbility,
                        )
                    ),
                    imageUri = "https://cards.scryfall.io/normal/front/b/9/b999a0fe-d2d0-4367-9abb-6ce5f3764f19.jpg?1783938121",
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Hristo D. Chukov"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78ee2013-29dc-4879-9d59-1b492996d297.jpg?1783911429"
        ruling("2024-06-07", "If the same mode is chosen more than once, you choose their relative order as you cast the spell. For example, if you choose the second mode of Eldrazi Confluence more than once, you choose the relative order to exile and return the target nonland permanents.")
        ruling("2024-06-07", "If a mode requires a target, you can select that mode only if there's a legal target available. Ignore the targeting requirements for modes you don't choose. Each time you select that mode, you can choose a different target, or you can choose the same target.")
        ruling("2024-06-07", "You choose the modes as you cast the spell. Once modes are chosen, they can't be changed.")
        ruling("2024-06-07", "No matter which combination of modes you choose, you always follow the instructions in the order they are written.")
        ruling("2024-06-07", "If all targets for the chosen modes become illegal before a Confluence resolves, the spell will be countered and none of its effects will happen. If at least one target is still legal, the spell will resolve but will have no effect on any illegal targets.")
        ruling("2024-06-07", "If a Confluence is copied, the effect that creates the copy will usually allow you to choose new targets, but you can't choose new modes.")
        ruling("2024-06-07", "No player can cast spells or activate abilities in between the modes of a resolving spell. Any abilities that trigger won't be put onto the stack until a spell is done resolving.")
    }
}
