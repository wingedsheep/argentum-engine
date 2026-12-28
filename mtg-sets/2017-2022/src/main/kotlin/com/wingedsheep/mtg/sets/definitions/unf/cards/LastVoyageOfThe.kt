package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val LastVoyageOfThe = card("Last Voyage of the _____") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, you may put a name sticker on it, then it becomes an Aura with enchant creature. Return a creature card from your graveyard to the battlefield and attach this Aura to it.\n" +
        "Enchanted creature gets +2/+0 for each name sticker on this Aura with seven or fewer letters.\n" +
        "When this Aura leaves the battlefield, sacrifice enchanted creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(StickerKind.NAME, EffectTarget.Self) then
            Effects.BecomeAura(GameObjectFilter.Creature) then
            Effects.Pipeline {
                val creatures = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
                val chosen = chooseExactly(1, creatures, prompt = "Return a creature card to the battlefield")
                move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                run(Effects.EnchantPutOntoBattlefield(chosen, keepRestriction = true))
            }
    }

    staticAbility {
        val count = DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.NameStickers(maxLetters = 7))
        ability = GrantDynamicStats(Filters.AttachedCreature, count * 2, DynamicAmounts.fixed(0))
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.SacrificeTarget(EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "78"
        artist = "Caio Monteiro"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b746c03f-85bf-429f-ba93-cd5d6a6999fb.jpg?1783920581"
        ruling("2022-10-07", "Similarly, if the enchantment leaves the battlefield before its enters-the-battlefield ability resolves, you won't be able to put a name sticker on it. However, you will be able to return a creature card from your graveyard to the battlefield.")
        ruling("2022-10-07", "If the Aura can't become attached to the creature (for example, if the creature has protection from black), the Aura will be placed into its owner's graveyard as a state-based action. The creature will remain on the battlefield.")
        ruling("2022-10-07", "This enchantment will become an Aura whether you put a name sticker on it or not. \"Last Voyage of the ________\" is kind of a disappointing name though.")
    }
}
